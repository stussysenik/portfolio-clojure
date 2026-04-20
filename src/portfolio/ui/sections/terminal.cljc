(ns portfolio.ui.sections.terminal
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [clojure.string :as str]))

(def commands
  {"help"    "Available commands: help, clear, about, works, contact, ls, date, whoami, echo"
   "about"   "Designer's OS — A spatial programming environment built with Electric Clojure + XTDB"
   "works"   "See /works for the full portfolio"
   "contact" "hello@stussysenik.com"
   "ls"      "hero/  works/  cv/  terminal/  process/  labs/  gallery/"
   "whoami"  "designer@os:~$"
   "date"    "command: date — use 'time' for bitemporal query"})

(defonce !history
  (atom [{:type :output :text "Designer's OS Terminal v3.0.0"}
         {:type :output :text "Type 'help' for available commands."}]))

(defonce !input (atom ""))

(e/defn TerminalSection []
  (e/client
    (let [history (e/watch !history)
          input (e/watch !input)]
      (dom/div
        (dom/props {:class "bg-black border border-white/5 font-mono text-sm min-h-[600px] flex flex-col"})
        (dom/div
          (dom/props {:class "px-4 py-2 border-b border-white/5 text-[10px] text-gray-600 uppercase tracking-widest flex justify-between"})
          (dom/text "Terminal")
          (dom/span (dom/props {:class "text-green-500"}) (dom/text "CONNECTED")))
        (dom/div
          (dom/props {:class "flex-grow p-4 overflow-auto space-y-1 text-xs"})
          (doseq [{:keys [type text]} history]
              (dom/div
                (dom/props {:class (case type :output "text-gray-400" :input "text-green-500" :error "text-red-500" "text-gray-400")})
                (dom/text (str (when (= type :input) "$ ") text)))))
        (dom/div
          (dom/props {:class "flex items-center px-4 py-2 border-t border-white/5"})
          (dom/span (dom/props {:class "text-green-500 mr-2"}) (dom/text "$"))
          (dom/input
            (dom/props {:type "text"})
            (dom/props {:value input})
            (dom/props {:class "flex-grow bg-transparent text-white outline-none text-xs"})
            (dom/props {:placeholder "Enter command..."})
            (dom/props {:autofocus ""})
            (dom/props {:oninput (fn [evt] (reset! !input (-> evt .-target .-value)))})
            (dom/props {:onkeydown (fn [evt] (when (= (.-key evt) "Enter") (let [cmd (str/trim input)] (when-not (str/blank? cmd) (swap! !history conj {:type :input, :text cmd}) (if (= cmd "clear") (reset! !history []) (if (= cmd "date") (swap! !history conj {:type :output, :text (str (js/Date.))}) (swap! !history conj {:type :output, :text (or (get commands cmd) (str "Command not found: " cmd ". Type 'help' for available commands."))}))) (reset! !input "")))))})))))))
