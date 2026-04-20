(ns portfolio.ui.sections.likes
  (:require [clojure.string :as str]
            [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn LikesSection []
  (e/client
    (let [likes (e/server (db/get-likes))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Likes")))
        (dom/div
          (dom/props {:class "grid gap-4 md:grid-cols-2"})
          (doseq [{:keys [title items]} likes]
            (dom/section
              (dom/props {:class "border border-white/5 bg-designer-gray p-5"})
              (dom/h3
                (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-4"})
                (dom/text title))
              (dom/p
                (dom/props {:class "text-sm text-gray-300"})
                (dom/text (str/join ", " items))))))))))
