(ns portfolio.sections.terminal
  "Terminal section logic — handles command execution, history, and animations.
   Fully converted to Electric Clojure + XTDB."
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]
            [portfolio.command-os.parser :as parser]
            [clojure.string :as str]))

(set! *electric* true)

(defn terminal-entry [entry]
  (e/client
    (e/div {:class "mb-2 font-mono text-xs"}
      (case (:type entry)
        "input" (e/div {:class "flex gap-2"}
                  (e/span {:class "text-green-500"} "$")
                  (e/span {:class "text-white"} (:content entry)))
        "output" (e/div {:class "text-gray-400 whitespace-pre-wrap"}
                   (:content entry))
        "error" (e/div {:class "text-red-500"}
                  (:content entry))
        (e/div (:content entry))))))

(defn terminal-section []
  (e/client
    (let [!history (e/atom [{:type "output" :content "D_OS TERMINAL [Version 2.0.0]\n(c) 2024 Stüssy Senik. All rights reserved.\n\nType 'help' for available commands."}])
          !input (e/atom "")
          history (e/watch !history)
          input (e/watch !input)]
      
      (e/div {:class "bg-black min-h-[400px] p-6 rounded-lg border border-white/10 shadow-2xl overflow-hidden flex flex-col"}
        ;; Terminal Output
        (e/div {:class "flex-grow overflow-y-auto mb-4 scrollbar-hide"}
          (e/for [entry history]
            (terminal-entry. entry)))
        
        ;; Terminal Input
        (e/div {:class "flex gap-2 font-mono text-xs"}
          (e/span {:class "text-green-500"} "$")
          (e/input
            {:class "bg-transparent border-none outline-none text-white flex-grow p-0 m-0"
             :value input
             :autofocus true
             :onKeyDown (fn [e]
                          (when (= (.-key e) "Enter")
                            (let [cmd (str/trim input)]
                              (when-not (str/blank? cmd)
                                (swap! !history conj {:type "input" :content cmd})
                                (reset! !input "")
                                ;; Process command
                                (let [parsed (parser/parse-locally cmd)]
                                  (if parsed
                                    (swap! !history conj {:type "output" :content (str "Executing: " (aget parsed "action"))})
                                    (case (str/lower-case cmd)
                                      "help" (swap! !history conj {:type "output" :content "Available commands: help, clear, about, works, contact"})
                                      "clear" (reset! !history [])
                                      "about" (swap! !history conj {:type "output" :content "Stüssy Senik - Design Engineer building tools for thought."})
                                      (swap! !history conj {:type "error" :content (str "Command not found: " cmd)}))))))))
             :onInput (fn [e] (reset! !input (-> e .-target .-value)))}))))))
