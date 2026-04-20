(ns portfolio.sections.works
  "Works section — Portfolio Gallery"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]
            [portfolio.components.works-table :as table]
            [portfolio.electric.components :as comps]))

(set! *electric* true)

(defn work-card [item]
  (e/client
    (e/div {:class "group relative bg-designer-gray p-6 rounded-none border border-white/10 hover:border-white/40 transition-all cursor-help"
            :onClick #(comps/inspect! item)}
      (e/div {:class "aspect-video bg-black/50 mb-4 overflow-hidden"}
        ;; Placeholder for project image/canvas
        (e/div {:class "w-full h-full flex items-center justify-center text-gray-800 font-mono text-xs"}
          "NO_SIGNAL.IMG"))
      
      (e/h3 {:class "text-xl font-bold uppercase tracking-tight"} (:work/title item))
      (e/p {:class "text-sm text-gray-500 mt-2 line-clamp-2"} (:work/description item))
      
      (e/div {:class "absolute top-4 right-4 opacity-0 group-hover:opacity-100 transition-opacity"}
        "↗"))))

(defn works-section []
  (e/client
    (let [as-of (e/watch comps/!as-of)
          items (e/server (db/get-works as-of))]
      (e/div {:class "p-8 md:p-16 max-w-7xl mx-auto"}
        (e/div {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"}
          (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} "Selected Works")
          (e/span {:class "font-mono text-xs text-gray-500"} (str "COUNT: " (count items))))
        
        ;; Featured Grid
        (e/div {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8 mb-24"}
          (e/for [item (filter :work/featured items)]
            (work-card. item)))

        ;; Detailed Table
        (e/div {:class "mt-24"}
          (e/h3 {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-8 border-l-2 border-white/20 pl-4"} "Archive / All Entries")
          (table/works-table.))))))
