(ns cuill.editor-test
  (:require [clojure.test :refer [deftest is testing]]
            [cuill.editor :as editor])
  (:import (com.googlecode.lanterna TerminalPosition TerminalSize)
           (com.googlecode.lanterna.input KeyStroke KeyType)
           (com.googlecode.lanterna.screen TerminalScreen)
           (com.googlecode.lanterna.terminal.virtual DefaultVirtualTerminal)
           (java.io IOException)))

(defn- character-key [ch]
  (KeyStroke. ^Character ch false false))

(defn- apply-keys [buffer & strokes]
  (reduce editor/handle-key buffer
          (map (fn [key]
                 (if (char? key)
                   (character-key key)
                   (KeyStroke. ^KeyType key)))
               strokes)))

(deftest editing-and-line-joins
  (let [buffer (apply-keys editor/empty-buffer \a \b
                           KeyType/ArrowLeft KeyType/Enter \日 \é
                           KeyType/Delete)]
    (is (= {:lines ["a" "日é"] :row 1 :column 2} buffer))
    (is (= {:lines ["a日é"] :row 0 :column 1}
           (apply-keys buffer KeyType/Home KeyType/Backspace)))
    (is (= {:lines ["aé"] :row 0 :column 1}
           (apply-keys buffer KeyType/Home KeyType/ArrowLeft KeyType/Delete KeyType/Delete)))
    (is (= {:lines ["a" "日"] :row 1 :column 1}
           (apply-keys buffer KeyType/Backspace)))
    (is (= {:lines ["a" "日é"] :row 1 :column 0}
           (apply-keys buffer KeyType/Home KeyType/ArrowLeft KeyType/ArrowRight)))))

(deftest cursor-boundaries
  (let [buffer {:lines ["abc" "" "xyz"] :row 0 :column 2}
        after-down (apply-keys buffer KeyType/ArrowDown)]
    (is (= 0 (:column after-down)))
    (is (= 2 (:column (apply-keys after-down KeyType/ArrowDown))))
    (is (= 2 (:column (apply-keys after-down KeyType/ArrowUp))))
    (is (= 0 (:column (apply-keys after-down KeyType/Home KeyType/ArrowDown))))
    (is (= {:lines ["abc" "" "xyz"] :row 2 :column 3}
           (apply-keys buffer KeyType/ArrowDown KeyType/ArrowDown KeyType/End KeyType/ArrowRight)))
    (is (= editor/empty-buffer
           (apply-keys editor/empty-buffer KeyType/ArrowLeft KeyType/ArrowUp
                       KeyType/Backspace KeyType/Delete KeyType/ArrowRight)))))

(deftest exit-and-unsupported-input
  (doseq [key [(KeyStroke. KeyType/EOF)
               (KeyStroke. KeyType/Escape)
               (KeyStroke. (Character/valueOf \x) true false)
               (KeyStroke. (Character/valueOf \X) true false true)]]
    (is (nil? (editor/handle-key editor/empty-buffer key))))
  (doseq [key [(KeyStroke. KeyType/Tab)
               (KeyStroke. (Character/valueOf \x) true true)
               (KeyStroke. (Character/valueOf \a) false true)
               (character-key \u0301)
               (character-key (char 0xD800))]]
    (is (= editor/empty-buffer (editor/handle-key editor/empty-buffer key)))))

(deftest draw-and-resize-viewport
  (let [terminal (DefaultVirtualTerminal. (TerminalSize. 6 3))
        buffer {:lines ["first" "second" "ab日cd"] :row 2 :column 5}]
    (with-open [screen (TerminalScreen. terminal)]
      (.startScreen screen)
      (is (= [1 1] (editor/render! screen buffer [0 0])))
      (is (= (TerminalPosition. 5 1) (.getCursorPosition screen)))
      (is (= "e" (.getCharacterString (.getFrontCharacter screen 0 0))))
      (is (= "日" (.getCharacterString (.getFrontCharacter screen 1 1))))
      (is (= "C" (.getCharacterString (.getFrontCharacter screen 0 2))))
      (.setTerminalSize terminal (TerminalSize. 4 1))
      (is (= (TerminalSize. 4 1) (.doResizeIfNecessary screen)))
      (is (= [2 3] (editor/render! screen buffer [1 1])))
      (is (= (TerminalPosition. 3 0) (.getCursorPosition screen)))
      (is (= " " (.getCharacterString (.getFrontCharacter screen 0 0))))
      (is (= "c" (.getCharacterString (.getFrontCharacter screen 1 0))))
      (is (= [2 2] (editor/render! screen (assoc buffer :column 2) [2 3])))
      (is (= "日" (.getCharacterString (.getFrontCharacter screen 0 0)))))))

(deftest terminal-loop-cleans-up
  (testing "the normal loop processes queued keys and exits private mode"
    (let [events (atom [])
          terminal (proxy [DefaultVirtualTerminal] [(TerminalSize. 40 5)]
                     (enterPrivateMode [] (swap! events conj :start))
                     (exitPrivateMode [] (swap! events conj :stop)))
          screen (TerminalScreen. terminal)]
      (.addInput terminal (character-key \a))
      (.addInput terminal (KeyStroke. KeyType/Escape))
      (editor/edit! screen)
      (is (= [:start :stop] @events))
      (is (= "a" (.getCharacterString (.getFrontCharacter screen 0 0))))))
  (testing "the screen is stopped after a read failure"
    (let [stopped? (atom false)
          terminal (proxy [DefaultVirtualTerminal] [(TerminalSize. 40 5)]
                     (pollInput [] (throw (IOException. "read failed")))
                     (exitPrivateMode [] (reset! stopped? true)))]
      (is (thrown-with-msg? IOException #"read failed"
                           (editor/edit! (TerminalScreen. terminal))))
      (is @stopped?))))
