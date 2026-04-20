(ns portfolio.ui.sections.academia
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn AcademiaSection []
  (e/client
    (let [papers (e/server (db/get-academia))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Academia")))
        (dom/div
          (dom/props {:class "space-y-0"})
          (doseq [paper papers]
            (dom/div
              (dom/props {:class "grid grid-cols-[60px_1fr] md:grid-cols-[80px_1fr] items-start py-4 border-b border-white/5 gap-4"})
              (dom/span
                (dom/props {:class "text-xs font-mono text-gray-600"})
                (dom/text (:year paper)))
              (dom/div
                (dom/h3
                  (dom/props {:class "text-sm font-bold uppercase tracking-tight"})
                  (dom/text (:title paper)))
                (dom/p
                  (dom/props {:class "text-xs text-gray-500 mt-1"})
                  (dom/text (str (:authors paper) " \u2014 " (:venue paper))))))))))))
