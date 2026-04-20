(ns portfolio.sections.cv
  "CV section — Timeline and Resume"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]))

(set! *electric* true)

(defn format-date [d]
  (if (or (nil? d) (= d "present"))
    "Present"
    (let [date (if (string? d) (js/Date. d) d)]
      (.toLocaleDateString date "en-US" #js {:year "numeric" :month "short"}))))

(defn cv-section []
  (e/client
    (let [cv (e/server (db/get-cv-data))]
      (e/div {:class "max-w-4xl mx-auto p-8 md:p-16"}
        ;; Header
        (e/header {:class "mb-16 border-b border-white/10 pb-8"}
          (e/h1 {:class "text-5xl font-black uppercase tracking-tighter mb-4"} (or (:cv/name cv) "NAME_NOT_FOUND"))
          (e/p {:class "text-xl font-mono text-gray-500 uppercase tracking-widest"} (or (:cv/title cv) "TITLE_NOT_FOUND"))
          (e/p {:class "mt-6 text-lg text-gray-400 max-w-2xl leading-relaxed"} (:cv/bio cv)))
        
        ;; Experience Placeholder
        (e/section {:class "mb-16"}
          (e/h2 {:class "text-xs font-mono text-gray-500 uppercase tracking-[0.3em] mb-8"} "Professional Experience")
          (e/div {:class "space-y-12"}
            (e/div {:class "group"}
              (e/div {:class "flex justify-between items-baseline mb-2"}
                (e/h3 {:class "text-2xl font-bold uppercase"} "Senior Design Engineer")
                (e/span {:class "font-mono text-sm text-gray-600"} "2022 — PRESENT"))
              (e/p {:class "text-gray-400"} "Leading the development of the Designer's OS and spatial interface research.")
              (e/div {:class "mt-4 flex gap-2"}
                (e/span {:class "text-[10px] px-2 py-1 bg-white/5 border border-white/10 text-gray-500 font-mono"} "CLOJURE")
                (e/span {:class "text-[10px] px-2 py-1 bg-white/5 border border-white/10 text-gray-500 font-mono"} "THREE.JS")
                (e/span {:class "text-[10px] px-2 py-1 bg-white/5 border border-white/10 text-gray-500 font-mono"} "WASM")))))
        
        ;; Skills
        (e/section
          (e/h2 {:class "text-xs font-mono text-gray-500 uppercase tracking-[0.3em] mb-8"} "Technical Stack")
          (e/div {:class "grid grid-cols-2 md:grid-cols-4 gap-4"}
            (e/for [skill ["CLOJURE" "ELECTRIC" "XTDB" "THREE.JS" "RUST" "ADA" "POSTCSS" "WEBGL"]]
              (e/div {:class "p-4 border border-white/5 hover:border-white/20 transition-colors text-center font-mono text-xs text-gray-400 uppercase"}
                skill))))))))
