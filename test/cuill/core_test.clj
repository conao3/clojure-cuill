(ns cuill.core-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [cuill.core :as core])
  (:import (com.googlecode.lanterna TerminalPosition TerminalSize)
           (com.googlecode.lanterna.terminal.virtual DefaultVirtualTerminal)
           (java.io IOException)))

(deftest help-does-not-open-a-terminal
  (with-redefs-fn {#'core/make-terminal #(throw (AssertionError. "Unexpected terminal"))}
    #(doseq [flag ["--help" "-h"]]
       (let [output (with-out-str (core/-main flag))]
         (is (str/includes? output "Usage:"))
         (is (str/includes? output "--edit"))))))

(deftest original-mode-and-resource-cleanup
  (testing "no arguments and legacy unused arguments still select the demo"
    (let [events (atom [])]
      (with-redefs-fn
        {#'core/make-terminal
         (fn [] (proxy [DefaultVirtualTerminal] []
                  (close [] (swap! events conj :close))))
         #'core/run-demo!
         (fn [_terminal _pause!] (swap! events conj :demo))}
        #(do (core/-main) (core/-main "unused")))
      (is (= [:demo :close :demo :close] @events))))
  (testing "demo failures still close the terminal"
    (let [closed? (atom false)]
      (with-redefs-fn
        {#'core/make-terminal
         (fn [] (proxy [DefaultVirtualTerminal] []
                  (putString [_text] (throw (IOException. "write failed")))
                  (close [] (reset! closed? true))))}
        #(is (thrown-with-msg? IOException #"write failed" (core/-main))))
      (is @closed?))))

(deftest demo-clips-text-and-resets-style
  (let [writes (atom [])
        style-resets (atom 0)
        pauses (atom 0)
        terminal (proxy [DefaultVirtualTerminal] [(TerminalSize. 3 2)]
                   (putString [s]
                     (swap! writes conj s))
                   (resetColorAndSGR []
                     (swap! style-resets inc)))]
    (#'core/run-demo! terminal #(swap! pauses inc))
    (is (= ["Hello\r\n" "Yel" "\r\n"] @writes))
    (is (= (TerminalPosition. 0 1) (.getCursorPosition terminal)))
    (is (= 1 @style-resets))
    (is (= 3 @pauses)))
  (let [reset? (atom false)
        terminal (proxy [DefaultVirtualTerminal] [(TerminalSize. 5 3)]
                   (putString [s]
                     (when (= "Yello" s) (throw (IOException. "colored write failed"))))
                   (resetColorAndSGR [] (reset! reset? true)))]
    (is (thrown-with-msg? IOException #"colored write failed"
                         (#'core/run-demo! terminal (constantly nil))))
    (is @reset?)))
