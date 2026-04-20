(ns portfolio.components.works-table
  "Works table component for detailed portfolio view"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]
            [portfolio.electric.components :as comps]
            [clojure.string :as str]))

            (set! *electric* true)

            (defn table-row [item]
            (e/client
             (e/tr {:class "group border-b border-white/5 hover:bg-white/[0.02] transition-colors cursor-help"
                    :onClick #(comps/inspect! item)}
               (e/td {:class "py-4 px-4 font-mono text-[10px] text-gray-500"}

            (str (or (:work/year item) "2024") "." (str/replace (format "%02d" (or (:work/month item) 1)) " " "0")))
      (e/td {:class "py-4 px-4"}
            (e/div {:class "flex items-center gap-3"}
                   (e/span {:class "font-bold uppercase tracking-tight text-sm"} (:work/title item))
                   (when (:work/featured item)
                     (e/span {:class (str "w-2 h-2 rounded-full " 
                                          (case (:work/featured item)
                                            "orange" "bg-orange-500"
                                            "electric-green" "bg-green-400"
                                            "ocean" "bg-blue-500"
                                            "bg-gray-500"))}))))
      (e/td {:class "py-4 px-4 hidden md:table-cell"}
            (e/div {:class "flex flex-wrap gap-1"}
                   (e/for [tag (:work/tools item)]
                     (e/span {:class "text-[9px] font-mono px-1.5 py-0.5 bg-white/5 text-gray-400 rounded-sm"}
                             tag))))
      (e/td {:class "py-4 px-4 text-right"}
            (e/div {:class "flex justify-end gap-4"}
                   (e/for [link (:work/links item)]
                     (e/a {:href (:url link)
                           :target "_blank"
                           :class "text-[10px] font-mono uppercase text-gray-500 hover:text-white transition-colors border-b border-transparent hover:border-white"}
                          (:label link))))))))

(defn works-table []
  (e/client
    (let [items (e/server (db/get-works))]
      (e/div {:class "w-full overflow-x-auto"}
        (e/table {:class "w-full text-left border-collapse"}
          (e/thead
            (e/tr {:class "border-b border-white/10 text-[10px] font-mono text-gray-500 uppercase tracking-widest"}
              (e/th {:class "py-4 px-4 font-normal"} "Date")
              (e/th {:class "py-4 px-4 font-normal"} "Project / Artifact")
              (e/th {:class "py-4 px-4 font-normal hidden md:table-cell"} "Tech / Tools")
              (e/th {:class "py-4 px-4 font-normal text-right"} "Links")))
          (e/tbody
            (e/for [item items]
              (table-row. item))))))))
