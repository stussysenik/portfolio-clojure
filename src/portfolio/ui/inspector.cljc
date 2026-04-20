(ns portfolio.ui.inspector
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(defonce !inspected-object (atom nil))

(e/defn InspectorOverlay []
  (e/client
    (let [obj (some-> @!inspected-object)]
      (when obj
        (dom/div
          (dom/props {:class "fixed bottom-12 right-4 w-80 bg-black/90 backdrop-blur-md border border-white/20 p-4 shadow-2xl z-50 font-mono text-[10px]"})
          (dom/div
            (dom/props {:class "flex justify-between items-center mb-3 pb-2 border-b border-white/10"})
            (dom/span
              (dom/props {:class "font-bold uppercase tracking-widest"})
              (dom/text "Inspector"))
            (dom/button
              (dom/props {:class "text-gray-500 hover:text-white cursor-pointer"})
              (dom/props {:onclick (fn* [] (reset! !inspected-object nil))})
              (dom/text "x")))
          (dom/div
            (dom/props {:class "space-y-3"})
            (dom/div
              (dom/span (dom/props {:class "text-gray-500 uppercase block mb-1"}) (dom/text "Identity"))
              (dom/span (dom/props {:class "text-blue-400"}) (dom/text (pr-str (:xt/id obj)))))
            (dom/div
              (dom/span (dom/props {:class "text-gray-500 uppercase block mb-1"}) (dom/text "Attributes"))
              (dom/pre
                (dom/props {:class "text-gray-400 bg-white/5 p-2 overflow-auto max-h-48 whitespace-pre-wrap border border-white/5"})
                (dom/text (pr-str obj))))))))))

(e/defn InspectorView []
  (e/client
    (let [summary (e/server (db/get-runtime-summary))
          system (e/server (db/get-system-config))]
      (dom/div
        (dom/props {:class "p-8 max-w-4xl mx-auto"})
        (dom/h2
          (dom/props {:class "text-3xl font-black uppercase mb-8"})
          (dom/text "System Inspector"))
        (dom/div
          (dom/props {:class "grid gap-6 md:grid-cols-2"})
          (dom/div
            (dom/props {:class "bg-designer-gray p-6 border border-white/10"})
            (dom/h3
              (dom/props {:class "text-xs font-mono text-gray-500 uppercase mb-4"})
              (dom/text "Database Status"))
            (dom/p
              (dom/props {:class "text-sm text-gray-300"})
              (dom/text "XTDB is live and seeded from the public content model."))
            (dom/div
              (dom/props {:class "mt-4 space-y-2 text-xs font-mono text-gray-500"})
              (dom/div (dom/text (str "Version: " (:system/version system))))
              (dom/div (dom/text (str "Runtime: " (:system/runtime system))))
              (dom/div (dom/text (str "Entities: " (:entity-count summary))))))
          (dom/div
            (dom/props {:class "bg-designer-gray p-6 border border-white/10"})
            (dom/h3
              (dom/props {:class "text-xs font-mono text-gray-500 uppercase mb-4"})
              (dom/text "Seeded Kinds"))
            (dom/div
              (dom/props {:class "space-y-2"})
              (doseq [[kind count] (:kinds summary)]
                (dom/div
                  (dom/props {:class "flex items-center justify-between border-b border-white/5 pb-2 text-sm"})
                  (dom/span
                    (dom/props {:class "font-mono text-xs uppercase tracking-widest text-gray-500"})
                    (dom/text (name kind)))
                  (dom/span
                    (dom/props {:class "text-white"})
                    (dom/text (str count))))))))))))
