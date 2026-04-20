(ns portfolio.ui.sections.blog
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn BlogSection []
  (e/client
    (let [posts (e/server (db/get-blog-posts))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Blog")))
        (dom/div
          (dom/props {:class "space-y-6"})
          (doseq [post posts]
            (dom/article
              (dom/props {:class "group border-b border-white/5 pb-6 hover:border-white/20 transition-colors"})
              (dom/div
                (dom/props {:class "flex items-baseline justify-between mb-2"})
                (dom/h3
                  (dom/props {:class "text-xl font-bold uppercase tracking-tight group-hover:text-white transition-colors"})
                  (dom/text (:title post)))
                (dom/time
                  (dom/props {:class "text-xs font-mono text-gray-600"})
                  (dom/text (:publishedAt post))))
              (dom/p
                (dom/props {:class "text-sm text-gray-500 mb-3"})
                (dom/text (:excerpt post)))
              (dom/div
                (dom/props {:class "flex flex-wrap gap-2"})
                (doseq [tag (:tags post)]
                  (dom/span
                    (dom/props {:class "text-[10px] px-2 py-0.5 bg-white/5 border border-white/10 text-gray-500 font-mono"})
                    (dom/text tag))))
              (dom/div
                (dom/props {:class "mt-4"})
                (dom/a
                  (dom/props {:href (str "https://stussysenik.com/blog/" (:slug post))})
                  (dom/props {:target "_blank"})
                  (dom/props {:rel "noreferrer"})
                  (dom/props {:class "font-mono text-[10px] uppercase tracking-[0.22em] text-gray-400 transition-colors hover:text-white"})
                  (dom/text "Read Article"))))))))))
