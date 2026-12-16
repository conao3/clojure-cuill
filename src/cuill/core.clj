(ns cuill.core
  (:require [cuill.editor :as editor])
  (:import (com.googlecode.lanterna TerminalPosition TerminalSize TextColor$ANSI)
           (com.googlecode.lanterna.screen TerminalScreen)
           (com.googlecode.lanterna.terminal DefaultTerminalFactory Terminal)))

(def ^:private usage
  "Usage: clj -M -m cuill.core [--edit | --help]

With no option, show the original Lanterna demo.
  --edit      Open a temporary scratch buffer (Ctrl-X or Esc to quit).
  -h, --help  Show this help without opening a terminal.")

(defn- make-terminal ^Terminal []
  (.createTerminal (DefaultTerminalFactory.)))

(defn- run-demo! [^Terminal terminal pause!]
  (.putString terminal "Hello\r\n")
  (.flush terminal)
  (pause!)
  (let [^TerminalPosition start (.getCursorPosition terminal)
        ^TerminalSize size (.getTerminalSize terminal)
        width (.getColumns size)
        height (.getRows size)
        text (subs "Yello" 0 (min width (count "Yello")))]
    (when (and (pos? width) (pos? height))
      (.setCursorPosition terminal
                          (max 0 (min (+ 3 (.getColumn start)) (- width (count text))))
                          (max 0 (min (+ 2 (.getRow start)) (dec height))))
      (.flush terminal)
      (pause!)
      (try
        (.setBackgroundColor terminal TextColor$ANSI/BLUE)
        (.setForegroundColor terminal TextColor$ANSI/YELLOW)
        (.putString terminal text)
        (finally
          (.resetColorAndSGR terminal)
          (.flush terminal)))
      (.putString terminal "\r\n")
      (.flush terminal)
      (pause!))))

(defn -main [& args]
  (case (vec args)
    (["-h"] ["--help"]) (println usage)
    ["--edit"] (with-open [terminal (make-terminal)]
                 (editor/edit! (TerminalScreen. terminal)))
    (with-open [terminal (make-terminal)]
      (run-demo! terminal #(Thread/sleep 2000)))))
