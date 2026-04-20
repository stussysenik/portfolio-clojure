(ns portfolio.ui.sections.cv
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn CvSection []
  (e/client
    (let [cv (e/server (db/get-cv-data))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "CV")))

        (dom/div
          (dom/props {:class "space-y-12"})
          (dom/div
            (dom/props {:class "mb-8"})
            (dom/h1
              (dom/props {:class "text-4xl font-black tracking-tighter"})
              (dom/text (:name cv)))
            (dom/p
              (dom/props {:class "text-lg text-gray-400 mt-1"})
              (dom/text (str (:title cv) " \u2014 " (:location cv))))
            (dom/p
              (dom/props {:class "text-sm text-gray-500 mt-4 max-w-2xl"})
              (dom/text (:bio cv))))

          (dom/section
            (dom/h3
              (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-6"})
              (dom/text "Experience"))
            (dom/div
              (dom/props {:class "space-y-6"})
              (doseq [exp (:experience cv)]
                (dom/div
                  (dom/props {:class "border-l-2 border-white/10 pl-6 hover:border-white/30 transition-colors"})
                  (dom/div
                    (dom/props {:class "flex items-baseline justify-between"})
                    (dom/h4
                      (dom/props {:class "text-lg font-bold uppercase tracking-tight"})
                      (dom/text (:role exp)))
                    (dom/span
                      (dom/props {:class "text-xs font-mono text-gray-600"})
                      (dom/text (:period exp))))
                  (dom/p
                    (dom/props {:class "text-sm text-gray-500 mt-1"})
                    (dom/text (:company exp)))
                  (dom/p
                    (dom/props {:class "text-sm text-gray-500 mt-2"})
                    (dom/text (:description exp)))))))

          (dom/section
            (dom/h3
              (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-6"})
              (dom/text "Education"))
            (dom/div
              (dom/props {:class "space-y-3"})
              (doseq [edu (:education cv)]
                (dom/div
                  (dom/props {:class "flex items-baseline justify-between border-b border-white/5 pb-3"})
                  (dom/div
                    (dom/h4 (dom/props {:class "font-bold"}) (dom/text (:degree edu)))
                    (dom/p (dom/props {:class "text-xs text-gray-500"}) (dom/text (:school edu))))
                  (dom/span (dom/props {:class "text-xs font-mono text-gray-600"}) (dom/text (:year edu)))))))

          (dom/section
            (dom/h3
              (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-6"})
              (dom/text "Skills"))
            (dom/div
              (dom/props {:class "grid grid-cols-1 md:grid-cols-2 gap-4"})
              (doseq [[category items] (:skills cv)]
                (dom/div
                  (dom/props {:class "bg-designer-gray p-4 border border-white/5"})
                  (dom/h4
                    (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-2"})
                    (dom/text category))
                  (dom/p
                    (dom/props {:class "text-sm text-gray-300"})
                    (dom/text items)))))))))))
