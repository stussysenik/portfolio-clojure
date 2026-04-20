(ns portfolio.ui.theme-switcher
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]))

(def themes
  {:minimal   "Minimal"
  :bw        "B&W"
  :studio    "Studio"
  :terminal  "Terminal"
  :darkroom  "Darkroom"})

#?(:clj (defonce !current-theme (atom "bw"))
   :cljs (defonce !current-theme (atom (or (.getItem js/localStorage "portfolio-theme") "bw"))))

(e/defn ThemeToggle []
  (e/client
    (let [current (e/watch !current-theme)]
      (dom/button
        (dom/props {:class "px-2 py-0.5 text-[9px] uppercase tracking-widest border border-white/10 hover:border-white/30 transition-colors cursor-pointer"})
        (dom/text (str "T:" (get themes (keyword current) "Minimal")))
        (dom/props {:onclick (fn [] (let [theme-order (mapv (comp name key) themes) idx (.indexOf (clj->js theme-order) current) next (nth theme-order (mod (inc idx) (count theme-order)))] (reset! !current-theme next) (.setItem js/localStorage "portfolio-theme" next) (.setAttribute js/document.body.parentElement "data-theme" next)))})))))
