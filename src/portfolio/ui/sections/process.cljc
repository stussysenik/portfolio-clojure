(ns portfolio.ui.sections.process
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn ProcessSection []
  (e/client
    (let [steps (e/server (db/get-process-steps))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Process")))
        (dom/div
          (dom/props {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6"})
          (doseq [{:keys [title description]} steps]
            (dom/div
              (dom/props {:class "bg-designer-gray p-6 border border-white/5 hover:border-white/20 transition-all"})
              (dom/div
                (dom/props {:class "text-xs font-mono uppercase tracking-[0.2em] text-gray-500 mb-4"})
                (dom/text title))
              (dom/h3
                (dom/props {:class "text-xl font-black uppercase tracking-tighter mb-2"})
                (dom/text title))
              (dom/p
                (dom/props {:class "text-sm text-gray-500"})
                (dom/text description)))))))))
