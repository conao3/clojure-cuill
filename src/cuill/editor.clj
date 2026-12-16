(ns cuill.editor
  (:import (com.googlecode.lanterna TerminalPosition TerminalSize TerminalTextUtils)
           (com.googlecode.lanterna.graphics TextGraphics)
           (com.googlecode.lanterna.input KeyStroke KeyType)
           (com.googlecode.lanterna.screen Screen TerminalScreen)))

(def empty-buffer {:lines [""] :row 0 :column 0})

(defn- at [buffer row col]
  (-> buffer
      (assoc :row row :column col)
      (dissoc :goal)))

(defn- move-vertical [{:keys [row column lines goal] :as buffer} delta]
  (let [target (+ row delta)
        goal (or goal column)]
    (if (< -1 target (count lines))
      (assoc buffer :row target :column (min goal (count (lines target))) :goal goal)
      buffer)))

(defn- replace-lines [lines start end replacement]
  (into (into [] (subvec lines 0 start))
        (concat replacement (subvec lines end))))

(defn- insertable? [ch]
  (when ch
    (let [code (int ch)]
      (and (not (Character/isISOControl code))
           (not (#{Character/FORMAT Character/SURROGATE Character/NON_SPACING_MARK
                   Character/COMBINING_SPACING_MARK Character/ENCLOSING_MARK
                   Character/LINE_SEPARATOR Character/PARAGRAPH_SEPARATOR}
                 (Character/getType code)))))))

(defn handle-key
  "Apply one terminal key to the scratch buffer, or return nil to quit."
  [{:keys [lines row column] :as buffer} ^KeyStroke key]
  (let [key-type (.getKeyType key)
        ch (.getCharacter key)
        line (lines row)
        end (count line)
        prev-row (dec row)
        next-row (inc row)
        last-row (dec (count lines))]
    (cond
      (or (= key-type KeyType/EOF) (= key-type KeyType/Escape)) nil
      (and (= key-type KeyType/Character) (.isCtrlDown key) (not (.isAltDown key))
           ch (= \x (Character/toLowerCase (char ch)))) nil
      (or (.isCtrlDown key) (.isAltDown key)) buffer
      (= key-type KeyType/Character)
      (if (insertable? ch)
        (-> buffer
            (assoc-in [:lines row] (str (subs line 0 column) ch (subs line column)))
            (at row (inc column)))
        buffer)
      (= key-type KeyType/Enter)
      (-> buffer
          (assoc :lines (replace-lines lines row next-row [(subs line 0 column) (subs line column)]))
          (at next-row 0))
      (= key-type KeyType/Backspace)
      (cond
        (pos? column)
        (-> buffer
            (assoc-in [:lines row] (str (subs line 0 (dec column)) (subs line column)))
            (at row (dec column)))
        (pos? row)
        (let [previous (lines prev-row)]
          (-> buffer
              (assoc :lines (replace-lines lines prev-row next-row [(str previous line)]))
              (at prev-row (count previous))))
        :else buffer)
      (= key-type KeyType/Delete)
      (cond
        (< column end)
        (-> buffer
            (assoc-in [:lines row] (str (subs line 0 column) (subs line (inc column))))
            (at row column))
        (< row last-row)
        (-> buffer
            (assoc :lines (replace-lines lines row (+ row 2) [(str line (lines next-row))]))
            (at row column))
        :else buffer)
      (= key-type KeyType/ArrowLeft)
      (cond
        (pos? column) (at buffer row (dec column))
        (pos? row) (at buffer prev-row (count (lines prev-row)))
        :else buffer)
      (= key-type KeyType/ArrowRight)
      (cond
        (< column end) (at buffer row (inc column))
        (< row last-row) (at buffer next-row 0)
        :else buffer)
      (= key-type KeyType/ArrowUp) (move-vertical buffer -1)
      (= key-type KeyType/ArrowDown) (move-vertical buffer 1)
      (= key-type KeyType/Home) (at buffer row 0)
      (= key-type KeyType/End) (at buffer row end)
      :else buffer)))

(defn- visible-start [current limit cursor]
  (cond
    (< cursor current) cursor
    (>= cursor (+ current limit)) (- (inc cursor) limit)
    :else current))

(defn- clip-line [^String line left width]
  (let [right (+ left width)
        result (StringBuilder.)]
    (loop [i 0
           cell 0]
      (if (or (= i (.length line)) (>= cell right))
        (str result)
        (let [ch (.charAt line i)
              next-cell (+ cell (if (TerminalTextUtils/isCharDoubleWidth ch) 2 1))]
          (cond
            (and (<= left cell) (<= next-cell right)) (.append result ch)
            (< cell left next-cell) (.append result \space))
          (recur (inc i) next-cell))))))

(defn render!
  "Draw the visible buffer and return the adjusted [top left] viewport."
  [^Screen screen {:keys [lines row column]} [top left :as viewport]]
  (let [^TerminalSize size (.getTerminalSize screen)
        width (.getColumns size)
        height (.getRows size)]
    (if (and (pos? width) (pos? height))
      (let [text-height (if (> height 1) (dec height) height)
            cell (TerminalTextUtils/getColumnWidth (subs (lines row) 0 column))
            top (visible-start top text-height row)
            left (visible-start left width cell)
            ^TextGraphics graphics (.newTextGraphics screen)]
        (.fill graphics \space)
        (doseq [line-index (range top (min (+ top text-height) (count lines)))]
          (.putString graphics 0 (- line-index top) (clip-line (lines line-index) left width)))
        (when (< text-height height)
          (let [status (str "Ctrl-X quit | Scratch " (inc row) ":" (inc column))]
            (.putString graphics 0 text-height (subs status 0 (min width (count status))))))
        (.setCursorPosition screen (TerminalPosition. (- cell left) (- row top)))
        (.refresh screen)
        [top left])
      viewport)))

(defn edit!
  "Run the scratch editor on a terminal screen. The caller owns the terminal."
  [^TerminalScreen screen]
  (try
    (.startScreen screen)
    (loop [buffer empty-buffer
           viewport [0 0]
           redraw? true]
      (let [resized? (.doResizeIfNecessary screen)
            viewport (if (or resized? redraw?) (render! screen buffer viewport) viewport)]
        (if-let [key (.pollInput screen)]
          (when-let [updated (handle-key buffer key)]
            (recur updated viewport (not= buffer updated)))
          (do
            ;; Poll so a resize also redraws when no keys are pressed.
            (Thread/sleep 25)
            (recur buffer viewport false)))))
    (finally
      (.stopScreen screen false))))
