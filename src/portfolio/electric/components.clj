(ns portfolio.electric.components
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]
            [portfolio.styles.theme :as styles]))

(set! *electric* true)

;; ---------------------------------------------------------------------------
;; Time Slider Component
;; ---------------------------------------------------------------------------

(defn time-slider []
  "Bitemporal time slider for exploring portfolio history"
  (e/client
    (let [current-date (e/atom (java.util.Date.))
          min-date (e/atom #inst "2024-01-01")
          max-date (e/atom (java.util.Date.))]
      
      (e/div {:class "time-slider w-full py-4"}
        (e/div {:class "flex justify-between text-sm mb-2"}
          (e/span (str (java.text.SimpleDateFormat. "yyyy-MM-dd") @min-date))
          (e/span (str (java.text.SimpleDateFormat. "yyyy-MM-dd") @current-date))
          (e/span (str (java.text.SimpleDateFormat. "yyyy-MM-dd") @max-date)))
        
        (e/input
          {:type "range"
           :min 0
           :max 100
           :value 50
           :class "w-full"
           :onInput (fn [e]
                      (let [value (-> e .-target .-value js/parseInt)
                            total-ms (-> @max-date .getTime (- @min-date .getTime))
                            new-time (+ (.getTime @min-date) (* total-ms (/ value 100)))
                            new-date (java.util.Date. new-time)]
                        (reset! current-date new-date)))
           :onChange (fn [e]
                       (let [value (-> e .-target .-value js/parseInt)]
                         (when (= value 100)
                           (e/server
                             (let [items (db/get-portfolio-as-of @current-date)]
                               (println "Loaded portfolio as of:" @current-date))))))})
        
        (e/div {:class "mt-4"}
          (e/server
            (let [items (db/get-portfolio-as-of @current-date)]
              (e/div
                (e/h3 "Portfolio as of " (java.text.SimpleDateFormat. "yyyy-MM-dd") @current-date))
                (e/p (count items) " items were active at this time")))))))))

;; ---------------------------------------------------------------------------
;; Inspector Component
;; ---------------------------------------------------------------------------

(defn inspector []
  "Smalltalk-inspired object inspector"
  (e/client
    (let [selected-obj (e/atom nil)
          obj-data (e/atom nil)]
      
      (e/div {:class "inspector fixed bottom-4 right-4 w-96 bg-gray-900 rounded-lg p-4 shadow-xl"}
        (e/h2 {:class "text-lg font-bold mb-4"} "Inspector")
        
        (if @selected-obj
          (e/div
            (e/h3 {:class "text-sm text-gray-400 mb-2"} (str "Type: " (type @selected-obj)))
            (e/pre {:class "text-xs overflow-auto max-h-64"} (pr-str @obj-data)))
          
          (e/div {:class "text-gray-500"}
            "Click on any element to inspect it"))
        
        (e/button
          {:class "mt-4 px-4 py-2 bg-blue-600 rounded text-white"
           :onClick (fn [] (reset! selected-obj nil))}
          "Clear")))))

;; ---------------------------------------------------------------------------
;; Blog Post Component
;; ---------------------------------------------------------------------------

(defn blog-post-component [post]
  "Individual blog post display"
  (e/client
    (e/article {:class "blog-post mb-8"}
      (e/h2 {:class "text-2xl font-bold mb-2"} (:title post))
      (e/p {:class "text-gray-400 text-sm mb-4"}
        (str "Published: " (java.text.SimpleDateFormat. "yyyy-MM-dd") (:post/published-at post)))
      (e/div {:class "prose"}
        (:post/content post)))))

;; ---------------------------------------------------------------------------
;; Scratchpad Component
;; ---------------------------------------------------------------------------

(defn scratchpad []
  "Live Clojure code editor"
  (e/client
    (let [code (e/atom "(defn hello [name] (str \"Hello, \" name \"!\"))")
          output (e/atom nil)]
      
      (e/div {:class "scratchpad bg-gray-900 border border-gray-700 rounded-lg p-4"}
        (e/h3 {:class "font-bold mb-4"} "Scratchpad")
        
        (e/textarea
          {:class "w-full h-32 p-2 bg-gray-800 rounded text-sm font-mono"
           :value @code
           :onChange (fn [e] (reset! code (-> e .-target .-value)))
           :spellCheck false})
        
        (e/button
          {:class "mt-2 px-4 py-2 bg-green-600 rounded text-white"
           :onClick (fn []
                     (e/server
                       (try
                         (let [result (load-string @code)]
                           (reset! output (str "=> " result)))
                         (catch Exception e
                           (reset! output (str "ERROR: " (.getMessage e)))))))}
          "Evaluate")
        
        (e/div {:class "mt-2 p-2 bg-gray-800 rounded text-sm font-mono"}
          @output)))))
