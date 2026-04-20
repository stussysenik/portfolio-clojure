(ns portfolio.ui.font-switcher
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]))

(def fonts
  {:inter       "Inter"
   :rubik       "Rubik"
   :crimson     "Crimson"
   :jetbrains   "JetBrains"
   :fira        "Fira"
   :space       "Space"
   :ibm-plex    "IBM Plex"})

#?(:clj (defonce !current-font (atom "inter"))
   :cljs (defonce !current-font (atom (or (.getItem js/localStorage "portfolio-font") "inter"))))

(e/defn FontToggle []
  (e/client
    (let [current (e/watch !current-font)]
      (dom/button
        (dom/props {:class "px-2 py-0.5 text-[9px] uppercase tracking-widest border border-white/10 hover:border-white/30 transition-colors cursor-pointer"})
        (dom/text (str "F:" (get fonts (keyword current) "Inter")))
        (dom/props {:onclick (fn [] (let [font-order (mapv (comp name key) fonts) idx (.indexOf (clj->js font-order) current) next (nth font-order (mod (inc idx) (count font-order)))] (reset! !current-font next) (.setItem js/localStorage "portfolio-font" next) (.setAttribute js/document.body.parentElement "data-font" next)))})))))
