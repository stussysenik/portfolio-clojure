(ns portfolio.ui.sections.minor
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]))

(def minor-items
  [{:text "Prefers monospace fonts for everything" :category "habits"}
   {:text "Collects mechanical keyboards" :category "things"}
   {:text "Believes the best UI has no UI" :category "philosophy"}
   {:text "Runs this portfolio on Electric Clojure" :category "meta"}
   {:text "Thinks in Hiccup, dreams in Hiccup" :category "habits"}
   {:text "Always carries a sketchbook" :category "things"}])

(e/defn MinorSection []
  (e/client
    (dom/div
      (dom/props {:class "p-8 md:p-16 max-w-3xl mx-auto"})
      (dom/div
        (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
        (dom/h2
          (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
          (dom/text "Minor")))
      (dom/div
        (dom/props {:class "space-y-2"})
        (doseq [item minor-items]
            (dom/div
              (dom/props {:class "flex items-center gap-4 py-2 border-b border-white/5"})
              (dom/span
                (dom/props {:class "text-[10px] font-mono text-gray-600 uppercase tracking-widest w-24 shrink-0"})
                (dom/text (:category item)))
              (dom/span
                (dom/props {:class "text-sm text-gray-400"})
                (dom/text (:text item)))))))))
