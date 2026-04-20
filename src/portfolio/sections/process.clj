(ns portfolio.sections.process
  "Process section — Visualizing the design and engineering lifecycle"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.data.content :as content]
            [clojure.string :as str]))

(set! *electric* true)

(defn process-section []
  (e/client
    (e/div {:class "p-8 md:p-16 max-w-7xl mx-auto"}
      (e/div {:class "flex items-baseline justify-between mb-16 border-b border-white/10 pb-4"}
        (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} "Design Process")
        (e/span {:class "font-mono text-xs text-gray-500"} "SYSTEM_FLOW.PROCESS"))
      
      (e/div {:class "grid grid-cols-1 lg:grid-cols-4 gap-8"}
        (e/for-indexed [idx step content/process-steps]
          (e/div {:class "relative group"}
            ;; Index / Number
            (e/div {:class "font-mono text-[10px] text-gray-600 mb-4"}
              (str "PHASE_" (:number step)))
            
            ;; Card
            (e/div {:class "bg-designer-gray p-8 border border-white/5 group-hover:border-white/20 transition-all min-h-[400px] flex flex-col justify-between"}
              (e/div
                (e/h3 {:class "text-xl font-bold uppercase mb-4 tracking-tight"} (:title step))
                (e/p {:class "text-sm text-gray-400 leading-relaxed mb-8"} (:description step)))
              
              ;; ASCII Art representation
              (e/pre {:class "text-[10px] text-gray-500 font-mono leading-tight bg-black/20 p-4 overflow-hidden"}
                     (:ascii step)))
            
            ;; Connector arrow for desktop
            (when (< idx 3)
              (e/div {:class "hidden lg:block absolute -right-4 top-1/2 -translate-y-1/2 z-10 text-white/20"}
                "→"))))))))
