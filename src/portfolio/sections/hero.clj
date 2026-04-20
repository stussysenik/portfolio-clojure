(ns portfolio.sections.hero
  "Hero section — The Designer's OS Entry Point"
  {:electric true}
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]
            [portfolio.components.donut :as donut]))

(set! *electric* true)

(defn donut-component []
  (e/client
    (let [!a (e/atom 0.0)
          !b (e/atom 0.0)
          buffers (donut/create-buffers)]
      
      (e/Effect
        (fn []
          (let [interval (js/setInterval 
                           (fn []
                             (swap! !a + 0.05)
                             (swap! !b + 0.03)) 
                           30)]
            #(js/clearInterval interval))))
      
      (e/pre {:class "font-mono text-[8px] leading-[8px] opacity-80 pointer-events-none"}
        (donut/compute-frame buffers @!a @!b)))))

(defn hero-section []
  (e/client
    (let [cv (e/server (db/get-cv-data))
          config (e/server (db/get-hero-config))]
      
      (e/div {:class "relative min-h-[80vh] flex flex-col items-center justify-center p-8 text-center"}
        
        ;; Background Donut
        (when (:hero/show-donut config)
          (e/div {:class "absolute inset-0 flex items-center justify-center -z-10"}
            [donut-component]))
        
        ;; Content
        (e/div {:class "max-w-2xl space-y-6"}
          (e/h1 {:class "text-6xl md:text-8xl font-black tracking-tighter uppercase"}
            (or (:hero/title config) "Designer's OS"))
          
          (e/p {:class "text-xl md:text-2xl font-light text-gray-400"}
            (or (:hero/tagline config) "Building the future of spatial computing."))
          
          (e/div {:class "flex flex-wrap justify-center gap-4 mt-8"}
            (e/div {:class "px-4 py-2 bg-white text-black font-bold uppercase tracking-widest text-sm"}
              "Open OS")
            (e/div {:class "px-4 py-2 border border-white text-white font-bold uppercase tracking-widest text-sm"}
              "View Works"))
          
          (e/div {:class "mt-12 text-sm text-gray-500 font-mono uppercase tracking-[0.2em]"}
            (str "Status: " (or (:cv/location cv) "Active"))))
        
        ;; Scroll Hint
        (e/div {:class "absolute bottom-8 left-1/2 -translate-x-1/2 animate-bounce"}
          "↓")))))
