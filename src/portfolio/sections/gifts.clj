(ns portfolio.sections.gifts
  "Gifts section — Creative exchange and physical artifacts"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.data.content :as content]))

(set! *electric* true)

(defn gifts-section []
  (e/client
    (let [cfg content/gifts-config]
      (e/div {:class "p-8 md:p-16 max-w-3xl mx-auto text-center"}
        (e/div {:class "mb-16 border-b border-white/10 pb-4 inline-block mx-auto"}
          (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} (:title cfg)))
        
        (e/div {:class "bg-designer-gray p-12 border border-white/5 relative overflow-hidden text-left"}
          (e/div {:class "relative z-10"}
            (e/p {:class "text-xl font-medium mb-8 leading-relaxed"} (:description cfg))
            (e/div {:class "font-mono text-sm text-gray-500 bg-black/40 p-6 mb-8"}
                   (:address cfg))
            (e/p {:class "text-[10px] font-mono text-gray-600 uppercase tracking-[0.2em]"}
                 (:manifesto cfg)))
          
          ;; Decorative background text
          (e/div {:class "absolute top-0 left-0 w-full h-full flex items-center justify-center opacity-[0.02] pointer-events-none select-none font-black text-[120px] uppercase"}
                 "EXCHANGE"))))))
