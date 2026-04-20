(ns portfolio.electric.components
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]
            [portfolio.styles.theme :as styles]))

(set! *electric* true)

;; Global State (Mirrored)
(def !as-of (e/atom (java.util.Date.)))
(def !inspected-object (e/atom nil))

(defn inspect! [obj]
  (reset! !inspected-object obj))

;; ---------------------------------------------------------------------------
;; Time Slider Component
;; ---------------------------------------------------------------------------

(defn time-slider []
  "Bitemporal time slider for exploring portfolio history"
  (e/client
    (let [current-date (e/watch !as-of)
          min-date #inst "2024-01-01"
          max-date (java.util.Date.)]
      
      (e/div {:class "bg-black/40 p-6 border border-white/10 rounded-none font-mono"}
        (e/div {:class "flex justify-between text-[10px] text-gray-500 mb-4 uppercase tracking-widest"}
          (e/span "Timeline Origin")
          (e/span {:class "text-white"} (str (java.text.SimpleDateFormat. "yyyy-MM-dd HH:mm") current-date))
          (e/span "Present"))
        
        (e/input
          {:type "range"
           :min 0
           :max 1000
           :value (let [total (- (.getTime max-date) (.getTime min-date))
                        elapsed (- (.getTime current-date) (.getTime min-date))]
                    (js/Math.floor (* 1000 (/ elapsed total))))
           :class "w-full appearance-none bg-white/10 h-[1px] cursor-crosshair accent-white"
           :onInput (fn [e]
                      (let [value (-> e .-target .-value js/parseInt)
                            total-ms (- (.getTime max-date) (.getTime min-date))
                            new-time (+ (.getTime min-date) (* total-ms (/ value 1000)))
                            new-date (java.util.Date. new-time)]
                        (reset! !as-of new-date)))})
        
        (e/div {:class "mt-6 flex gap-4"}
          (e/button {:class "px-3 py-1 bg-white text-black text-[10px] uppercase font-bold hover:bg-gray-200 transition-colors"
                     :onClick (fn [] (reset! !as-of (java.util.Date.)))}
            "Reset to Present")
          (e/div {:class "text-[10px] text-gray-600 self-center"}
            "Bitemporal state is active. Database views are filtered by valid-time."))))))

;; ---------------------------------------------------------------------------
;; Inspector Component
;; ---------------------------------------------------------------------------

(defn inspector []
  "Smalltalk-inspired object inspector"
  (e/client
    (let [obj (e/watch !inspected-object)]
      (e/div {:class "fixed bottom-8 right-8 w-80 bg-black/90 backdrop-blur-md border border-white/20 p-6 shadow-2xl z-50 font-mono transition-all"
              :style {:display (if obj "block" "none")}}
        (e/div {:class "flex justify-between items-center mb-6 pb-2 border-b border-white/10"}
          (e/h2 {:class "text-xs font-bold uppercase tracking-widest"} "Object Inspector")
          (e/button {:class "text-gray-500 hover:text-white" :onClick #(reset! !inspected-object nil)} "×"))
        
        (if obj
          (e/div {:class "space-y-4"}
            (e/div
              (e/span {:class "text-[10px] text-gray-500 uppercase block mb-1"} "Identity")
              (e/span {:class "text-xs text-blue-400"} (str (:xt/id obj) (when-not (:xt/id obj) "GLOBAL_VAR"))))
            
            (e/div
              (e/span {:class "text-[10px] text-gray-500 uppercase block mb-1"} "Attributes")
              (e/pre {:class "text-[10px] text-gray-400 bg-white/5 p-2 overflow-auto max-h-64 whitespace-pre-wrap border border-white/5"}
                     (pr-str obj)))
            
            (e/div {:class "pt-4"}
              (e/button {:class "w-full py-2 bg-white/5 border border-white/10 text-[10px] uppercase hover:bg-white/10 transition-colors"
                         :onClick #(println "Edit Mode TBD")}
                "Open in Editor")))
          
          (e/div {:class "py-12 text-center"}
            (e/p {:class "text-[10px] text-gray-600 uppercase animate-pulse"} "Waiting for selection...")))))))

;; ---------------------------------------------------------------------------
;; Scratchpad Component
;; ---------------------------------------------------------------------------

(defn scratchpad []
  "Live Clojure code editor"
  (e/client
    (let [code (e/atom "(defn hello [name] (str \"Hello, \" name \"!\"))\n\n(hello \"Designer\")")
          output (e/atom nil)]
      
      (e/div {:class "scratchpad bg-black border border-white/10 rounded-none p-6 font-mono"}
        (e/div {:class "flex items-center justify-between mb-4"}
          (e/h3 {:class "text-[10px] font-bold text-gray-500 uppercase tracking-widest"} "Live Scratchpad")
          (e/span {:class "text-[9px] text-green-500"} "REPL_READY"))
        
        (e/textarea
          {:class "w-full h-48 p-4 bg-white/5 border border-white/5 text-white text-xs font-mono outline-none focus:border-white/20 transition-colors"
           :value @code
           :onChange (fn [e] (reset! code (-> e .-target .-value)))
           :spellCheck false})
        
        (e/div {:class "flex gap-4 mt-4"}
          (e/button
            {:class "px-4 py-2 bg-white text-black text-[10px] font-bold uppercase hover:bg-gray-200 transition-colors"
             :onClick (fn []
                       (e/server
                         (try
                           (let [result (load-string @code)]
                             (reset! output (str "=> " (pr-str result))))
                           (catch Exception e
                             (reset! output (str "ERROR: " (.getMessage e)))))))}
            "Execute")
          (e/button
            {:class "px-4 py-2 bg-transparent border border-white/10 text-white text-[10px] font-bold uppercase hover:bg-white/5 transition-colors"
             :onClick #(reset! output nil)}
            "Clear"))
        
        (when @output
          (e/div {:class "mt-4 p-4 bg-white/5 border border-white/5 text-[10px] font-mono text-gray-400 break-words"}
            @output))))))
