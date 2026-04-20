(ns portfolio.sections.labs
  (:require [electric.compiler :as e]
            [portfolio.data.labs :as data]
            [portfolio.wasm.loader :as wasm]
            [clojure.string :as str]))

#?(:cljs (defonce !selected-lab (e/atom nil)))

(defn lab-card [lab]
  (e/client
    (let [{:keys [slug title description status tags entry-point required-features]} lab]
      (e/div {:class "group bg-designer-gray/40 border border-white/5 p-6 hover:border-white/20 transition-all flex flex-col gap-4"}
        (e/div {:class "flex justify-between items-start"}
          (e/h3 {:class "text-lg font-black uppercase tracking-tight"} title)
          (e/span {:class (str "text-[10px] px-2 py-0.5 border " (data/get-status-class status))}
            (data/get-status-label status)))
        
        (e/p {:class "text-sm text-gray-400 leading-relaxed line-clamp-3"}
          description)
        
        (e/div {:class "flex flex-wrap gap-2"}
          (e/for [tag tags]
            (e/span {:class "text-[9px] font-mono text-gray-600 uppercase"}
              (str "#" tag))))
        
        (e/div {:class "mt-auto pt-4 flex items-center justify-between border-t border-white/5"}
          (e/div {:class "flex gap-2"}
            (e/for [feature required-features]
              (e/div {:title (str "Requires " feature)
                      :class (str "w-2 h-2 rounded-full " 
                                  (if (data/check-feature feature) "bg-green-500" "bg-red-500"))})))
          
          (e/button {:class "text-[10px] font-mono uppercase tracking-widest px-4 py-2 bg-white text-black hover:bg-gray-200 transition-colors"
                     :disabled (not (:supported (data/check-all-features required-features)))
                     :onClick (fn [e] (reset! !selected-lab lab))}
            "Run Experiment"))))))

(defn labs-section []
  (e/client
    (e/div {:class "p-8 md:p-16 max-w-7xl mx-auto"}
      (e/header {:class "mb-12"}
        (e/h2 {:class "text-5xl font-black uppercase tracking-tighter mb-4"} "The Lab")
        (e/p {:class "text-gray-500 max-w-2xl font-mono text-sm uppercase tracking-wide"}
          "Sandboxed experiments in WebGPU, WASM, and high-performance rendering. Use with caution."))
      
      (e/div {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"}
        (e/for [lab data/labs]
          [lab-card lab]))
      
      ;; Lab Overlay / Runner
      (let [lab (e/watch !selected-lab)]
        (when lab
          (e/div {:class "fixed inset-0 z-50 bg-black flex flex-col"}
            ;; Runner Header
            (e/header {:class "p-4 border-b border-white/10 flex items-center justify-between"}
              (e/div {:class "flex items-center gap-4"}
                (e/span {:class "font-black uppercase"} (:title lab))
                (e/span {:class "text-[10px] font-mono text-gray-500"} (str " budget: " (:memory-budget lab) "MB")))
              (e/button {:class "text-white hover:text-red-500 transition-colors"
                         :onClick (fn [e] (reset! !selected-lab nil))}
                "CLOSE [X]"))
            
            ;; Runner Frame
            (e/div {:class "flex-grow relative"}
              (e/iframe {:src (:entry-point lab)
                         :class "w-full h-full border-none"}))))))))
