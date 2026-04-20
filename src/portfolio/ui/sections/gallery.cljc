(ns portfolio.ui.sections.gallery
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(def categories ["all" "motion" "design" "art"])

(defonce !active-filter (atom "all"))

(e/defn GallerySection []
  (e/client
    (let [active-filter (e/watch !active-filter)
          gallery-items (e/server (db/get-gallery-items))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-7xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Gallery")))
        (dom/div
          (dom/props {:class "flex gap-2 mb-8 flex-wrap"})
          (doseq [cat categories]
            (dom/button
              (dom/props {:class (str "px-3 py-1 text-xs font-mono uppercase tracking-widest transition-colors cursor-pointer border "
                                      (if (= active-filter cat)
                                        "text-white border-white bg-white/5"
                                        "text-gray-500 border-white/10 hover:border-white/30"))})
              (dom/props {:onclick (fn [] (reset! !active-filter cat))})
              (dom/text cat))))
        (dom/div
          (dom/props {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"})
          (doseq [item gallery-items]
            (when (or (= active-filter "all")
                      (= active-filter (:category item)))
              (dom/div
                (dom/props {:class "group bg-designer-gray border border-white/5 hover:border-white/20 transition-all overflow-hidden"})
                (dom/img
                  (dom/props {:src (:imageUrl item)})
                  (dom/props {:alt (:title item)})
                  (dom/props {:class "w-full aspect-video object-cover"}))
                (dom/div
                  (dom/props {:class "p-4"})
                  (dom/h3
                    (dom/props {:class "text-sm font-bold uppercase tracking-tight"})
                    (dom/text (:title item)))
                  (dom/span
                    (dom/props {:class "text-[10px] font-mono text-gray-500 uppercase tracking-widest"})
                    (dom/text (:category item))))))))))))
