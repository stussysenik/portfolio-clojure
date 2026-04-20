(ns portfolio.sections.talks
  "Talks section — Public speaking and presentations"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.data.content :as content]))

(set! *electric* true)

(defn talks-section []
  (e/client
    (e/div {:class "p-8 md:p-16 max-w-5xl mx-auto"}
      (e/div {:class "flex items-baseline justify-between mb-16 border-b border-white/10 pb-4"}
        (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} "Talks")
        (e/span {:class "font-mono text-xs text-gray-500"} "PUBLIC_OUTPUT.MD"))
      
      (e/div {:class "space-y-8"}
        (e/for [talk content/sorted-talks]
          (e/div {:class "group flex flex-col md:flex-row md:items-center justify-between py-6 border-b border-white/5"}
            (e/div
              (e/span {:class "text-[10px] font-mono text-gray-600 mb-1 block"} (str (:year talk) "." (or (:month talk) "00")))
              (e/h3 {:class "text-xl font-bold uppercase group-hover:text-blue-400 transition-colors"} (:title talk)))
            
            (e/div {:class "flex gap-4 mt-4 md:mt-0"}
              (e/for [link (:links talk)]
                (e/a {:href (:url link) :class "text-xs font-mono uppercase text-gray-500 hover:text-white border-b border-transparent hover:border-white"}
                  (:label link))))))))))
