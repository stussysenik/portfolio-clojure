(ns portfolio.sections.likes
  "Likes section — A curated list of things I appreciate"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.data.content :as content]))

(set! *electric* true)

(defn likes-section []
  (e/client
    (e/div {:class "p-8 md:p-16 max-w-5xl mx-auto"}
      (e/div {:class "flex items-baseline justify-between mb-16 border-b border-white/10 pb-4"}
        (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} "Likes")
        (e/span {:class "font-mono text-xs text-gray-500"} "AFFINITY_MAP.LOG"))
      
      (e/div {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-12"}
        (e/for [category content/likes]
          (e/div {:class "space-y-4"}
            (e/h3 {:class "text-xs font-mono text-gray-500 uppercase tracking-widest border-l-2 border-white/20 pl-4"} 
                  (:title category))
            (e/ul {:class "space-y-2"}
              (e/for [item (:items category)]
                (e/li {:class "text-sm text-gray-400 font-medium"} item)))))))))
