(ns portfolio.ui.sections.labs
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn LabsSection []
  (e/client
    (let [labs (e/server (db/get-labs))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Labs"))
          (dom/span
            (dom/props {:class "font-mono text-xs text-gray-500"})
            (dom/text (str "EXPERIMENTS: " (count labs)))))
        (dom/div
          (dom/props {:class "grid grid-cols-1 md:grid-cols-2 gap-6"})
          (doseq [{:keys [title status description tech]} labs]
            (dom/div
              (dom/props {:class "bg-designer-gray p-6 border border-white/5 hover:border-white/20 transition-all"})
              (dom/div
                (dom/props {:class "flex items-center justify-between mb-3"})
                (dom/h3
                  (dom/props {:class "text-lg font-bold uppercase tracking-tight"})
                  (dom/text title))
                (dom/span
                  (dom/props {:class (str "text-[9px] px-2 py-0.5 font-mono uppercase tracking-widest border " (case status :active "text-green-500 border-green-500/30" :planned "text-yellow-500 border-yellow-500/30" "text-gray-500 border-white/10"))})
                  (dom/text (name status))))
              (dom/p
                (dom/props {:class "text-sm text-gray-500 mb-3"})
                (dom/text description))
              (dom/div
                (dom/props {:class "flex gap-2"})
                (doseq [t tech]
                  (dom/span
                    (dom/props {:class "text-[10px] px-2 py-0.5 bg-white/5 border border-white/10 text-gray-500 font-mono"})
                    (dom/text t)))))))))))
