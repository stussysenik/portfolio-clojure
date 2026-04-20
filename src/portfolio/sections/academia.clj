(ns portfolio.sections.academia
  "Academia section — Research papers and academic output"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.data.content :as content]))

(set! *electric* true)

(defn academia-section []
  (e/client
    (e/div {:class "p-8 md:p-16 max-w-5xl mx-auto"}
      (e/div {:class "flex items-baseline justify-between mb-16 border-b border-white/10 pb-4"}
        (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} "Academia")
        (e/span {:class "font-mono text-xs text-gray-500"} "RESEARCH_INDEX.TXT"))
      
      (e/div {:class "space-y-12"}
        (e/for [entry content/academic-entries]
          (e/div {:class "max-w-3xl"}
            (e/span {:class "text-[10px] font-mono text-gray-600 mb-2 block"} 
                    (str (:journal entry) " // " (:year entry)))
            (e/h3 {:class "text-xl font-bold uppercase mb-4 leading-tight"} (:title entry))
            (e/p {:class "text-sm text-gray-500 mb-6"} (str "Authors: " (:authors entry)))
            (e/a {:href (:url entry) :class "text-xs font-mono uppercase text-white border-b border-white hover:text-gray-400 hover:border-gray-400 transition-colors"}
                 "Read Paper ↗")))))))
