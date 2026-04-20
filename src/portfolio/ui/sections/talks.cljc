(ns portfolio.ui.sections.talks
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn TalksSection []
  (e/client
    (let [talks (e/server (db/get-talks))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Talks")))
        (dom/div
          (dom/props {:class "space-y-0"})
          (doseq [talk talks]
            (dom/div
              (dom/props {:class "grid grid-cols-[100px_1fr_auto] md:grid-cols-[120px_1fr_auto] items-center py-4 border-b border-white/5 hover:border-white/20 transition-colors group gap-4"})
              (dom/span
                (dom/props {:class "text-xs font-mono text-gray-600"})
                (dom/text (:date talk)))
              (dom/div
                (dom/h3
                  (dom/props {:class "text-sm font-bold uppercase tracking-tight"})
                  (dom/text (:title talk)))
                (dom/p
                  (dom/props {:class "text-xs text-gray-500"})
                  (dom/text (:event talk))))
              (dom/a
                (dom/props {:href (:url talk)})
                (dom/props {:class "text-xs font-mono text-gray-600 group-hover:text-white transition-colors"})
                (dom/text (:type talk))))))))))
