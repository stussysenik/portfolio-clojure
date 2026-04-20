(ns portfolio.sections.os
  "OS section — System configuration and environment state"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]))

(set! *electric* true)

(defn status-item [label value]
  (e/client
    (e/div {:class "flex justify-between items-center py-2 border-b border-white/5"}
      (e/span {:class "text-[10px] font-mono text-gray-500 uppercase"} label)
      (e/span {:class "text-[10px] font-mono text-white"} (str value)))))

(defn os-section []
  (e/client
    (let [sys-config (e/server (db/get-system-config))
          hero-config (e/server (db/get-hero-config))]
      (e/div {:class "p-8 md:p-16 max-w-3xl mx-auto"}
        (e/div {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"}
          (e/h2 {:class "text-3xl font-black uppercase tracking-tighter"} "System Preferences")
          (e/span {:class "font-mono text-xs text-gray-500"} "D_OS.CORE"))
        
        (e/div {:class "grid grid-cols-1 md:grid-cols-2 gap-12"}
          ;; System Info
          (e/section
            (e/h3 {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-6 border-l-2 border-white/20 pl-4"} "Kernel & Version")
            (e/div {:class "bg-designer-gray p-6 border border-white/5"}
              (status-item. "System" "Designer's OS")
              (status-item. "Version" (or (:system/version sys-config) "2.0.0"))
              (status-item. "Runtime" "Electric Clojure v3")
              (status-item. "Database" "XTDB v2 (Bitemporal)")
              (status-item. "Mode" (str (or (:system/mode sys-config) "production")))))

          ;; Appearance
          (e/section
            (e/h3 {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-6 border-l-2 border-white/20 pl-4"} "Environment")
            (e/div {:class "bg-designer-gray p-6 border border-white/5"}
              (status-item. "Theme" "Studio Dark")
              (status-item. "Hero Title" (:hero/title hero-config))
              (status-item. "Show Donut" (str (:hero/show-donut hero-config)))
              (status-item. "Bitemporal" "Enabled")
              (status-item. "WASM" "Active"))))))))
