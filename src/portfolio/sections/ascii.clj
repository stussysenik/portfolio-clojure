(ns portfolio.sections.ascii
  (:require [electric.compiler :as e]
            [portfolio.data.content :as data]
            [clojure.string :as str]))

(def topology-diagram
  "
    ┌─────────────────┐       ┌─────────────────┐       ┌─────────────────┐
    │     CORE A      │       │     CORE B      │       │     CORE C      │
    │   (Research)    │ ───▶  │  (Implementation)│ ───▶  │   (Deployment)  │
    └────────┬────────┘       └────────┬────────┘       └────────┬────────┘
             │                         │                         │
             ▼                         ▼                         ▼
    ┌─────────────────┐       ┌─────────────────┐       ┌─────────────────┐
    │      EDN        │       │     HICCUP      │       │     XTDB        │
    │   (Structure)   │ ───▶  │     (View)      │ ───▶  │   (Bitemporal)  │
    └─────────────────┘       └─────────────────┘       └─────────────────┘
")

(defn ascii-section []
  (e/client
    (e/div {:class "p-8 md:p-16 max-w-5xl mx-auto flex flex-col items-center justify-center min-h-[60vh]"}
      (e/header {:class "mb-12 text-center"}
        (e/div {:class "flex items-center justify-center gap-2 mb-2"}
          (e/span {:class "text-white font-mono"} "◆")
          (e/h2 {:class "text-xs font-mono tracking-[0.3em] uppercase text-gray-400"} "System Topology"))
        (e/h1 {:class "text-4xl font-black uppercase tracking-tighter"} "The Architecture"))
      
      (e/div {:class "w-full bg-designer-gray/20 border border-white/5 p-8 md:p-12 overflow-x-auto relative group"}
        ;; Decorative corners
        (e/div {:class "absolute top-0 left-0 w-2 h-2 border-t border-l border-white/20"})
        (e/div {:class "absolute top-0 right-0 w-2 h-2 border-t border-r border-white/20"})
        (e/div {:class "absolute bottom-0 left-0 w-2 h-2 border-b border-l border-white/20"})
        (e/div {:class "absolute bottom-0 right-0 w-2 h-2 border-b border-r border-white/20"})
        
        (e/pre {:class "font-mono text-[10px] md:text-sm leading-tight text-white/80 group-hover:text-white transition-colors selection:bg-white selection:text-black"}
          topology-diagram))
      
      (e/footer {:class "mt-12 grid grid-cols-1 md:grid-cols-3 gap-8 text-[10px] font-mono uppercase tracking-widest text-gray-500"}
        (e/div {:class "space-y-2"}
          (e/span {:class "text-white block"} "01_DATA_STRUCTURE")
          (e/p {:class "normal-case text-gray-600 tracking-normal"} 
            "Immutable EDN files serve as the primary source of truth for all content and configuration."))
        
        (e/div {:class "space-y-2"}
          (e/span {:class "text-white block"} "02_UI_COMPOSITION")
          (e/p {:class "normal-case text-gray-600 tracking-normal"} 
            "Functional Hiccup templates are compiled via Electric into highly efficient DOM operations."))
        
        (e/div {:class "space-y-2"}
          (e/span {:class "text-white block"} "03_STATE_DYNAMICS")
          (e/p {:class "normal-case text-gray-600 tracking-normal"} 
            "XTDB provides bitemporal persistence, enabling the system to reason about time and history."))))))
