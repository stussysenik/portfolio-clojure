(ns portfolio.sections.minor
  "Minor section — Small experiments and side notes"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.data.content :as content]))

(set! *electric* true)

(defn minor-section []
  (e/client
    (e/div {:class "p-8 md:p-16 max-w-5xl mx-auto"}
      (e/div {:class "flex items-baseline justify-between mb-16 border-b border-white/10 pb-4"}
        (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} "Minor Notes")
        (e/span {:class "font-mono text-xs text-gray-500"} "SIDE_CHANNEL.TXT"))
      
      (e/div {:class "grid grid-cols-1 md:grid-cols-2 gap-8"}
        (e/p {:class "text-gray-400 text-sm"} "Small experiments, tools, and side notes that don't fit into the main categories but inform the overall practice.")))))
