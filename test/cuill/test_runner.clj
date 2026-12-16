(ns cuill.test-runner
  (:require [clojure.test :as test]
            [cuill.core-test]
            [cuill.editor-test]))

(defn -main [& _args]
  (let [{:keys [fail error]} (test/run-tests 'cuill.core-test 'cuill.editor-test)]
    (when (pos? (+ fail error))
      (System/exit 1))))
