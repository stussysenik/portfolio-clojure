(ns portfolio.electric.app
  "Main Electric application component"
  (:require
   [electric.compiler :as e]
   [portfolio.db.queries :as db]
   [portfolio.styles.theme :as styles]
   [clojure.tools.logging :as log]))

;; ---------------------------------------------------------------------------
;; Root Component
;; ---------------------------------------------------------------------------

(defn root-component []
  (e/client
    (e/div {:class "min-h-screen bg-gray-900 text-white"}
      (e/div {:class "max-w-7xl mx-auto px-4 sm:px-6 lg:px-8"}
        (e/h1 {:class "text-4xl font-bold text-center my-8"}
          "Designer's OS - Portfolio")
        
        ;; Navigation
        (e/nav {:class "flex justify-center space-x-8 mb-12"}
          (e/a {:class "text-blue-400 hover:text-blue-300" :href "/"} "Home")
          (e/a {:class "text-blue-400 hover:text-blue-300" :href "/lab"} "Lab")
          (e/a {:class "text-blue-400 hover:text-blue-300" :href "/blog"} "Blog")
          (e/a {:class "text-blue-400 hover:text-blue-300" :href "/inspector"} "Inspector"))
        
        ;; Dynamic content from Electric server
        (e/server
          (let [items (db/get-portfolio-items)]
            (e/div {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8"}
              (e/for [item items]
                (portfolio.sections.item/component item)))))
        
        ;; Three.js Canvas
        (e/div {:class "mt-16 h-96"}
          (portfolio.threejs.scene/main-scene))
        
        ;; Time Slider
        (e/div {:class "mt-16"}
          (portfolio.components.time-slider/time-slider))
        
        ;; Connection Status
        (connection-status)))))

;; ---------------------------------------------------------------------------
;; Connection Status Component
;; ---------------------------------------------------------------------------

(defn connection-status []
  (e/client
    (let [connected? (e/atom false)]
      (e/Effect
        (fn []
          (let [check-connection (fn []
                                   (e/server
                                     (reset! connected? true)
                                     :catch (fn [e]
                                               (reset! connected? false))))]
            (add-watch connected? :recheck check-connection)
            (check-connection)
            #(remove-watch connected? :recheck)))
        (recur))
      
      (e/div {:class (str "fixed bottom-4 right-4 px-4 py-2 rounded "
                         (if @connected? "bg-green-500" "bg-red-500"))}
        (if @connected?
          (e/span "✓ Connected")
          (e/span "✗ Connecting..."))))))

;; ---------------------------------------------------------------------------
;; Page Router
;; ---------------------------------------------------------------------------

(defn home-page []
  (e/client
    (e/div
      (root-component))))

(defn lab-page []
  (e/client
    (e/div {:class "min-h-screen bg-gray-900 text-white p-8"}
      (e/h1 {:class "text-3xl font-bold mb-8"} "The Lab")
      (e/p "Experimental playground with real-time collaboration")
      
      ;; Collaborative canvas
      (e/div {:class "h-96 border border-gray-700 rounded-lg"}
        (portfolio.threejs.scene/collaborative-canvas)))))

(defn blog-page []
  (e/client
    (e/div {:class "min-h-screen bg-gray-900 text-white p-8"}
      (e/h1 {:class "text-3xl font-bold mb-8"} "Blog")
      
      ;; Blog posts from Sanity
      (e/server
        (let [posts (db/get-blog-posts)]
          (e/div {:class "space-y-12"}
            (e/for [post posts]
              (portfolio.components.blog-post/post-component post))))))))

(defn inspector-page []
  (e/client
    (e/div {:class "min-h-screen bg-gray-800 text-white p-8"}
      (e/h1 {:class "text-3xl font-bold mb-8"} "Inspector")
      
      ;; Inspector UI
      (portfolio.components.inspector/inspector)
      
      ;; Live code editor
      (e/div {:class "mt-8"}
        (e/h2 {:class "text-xl font-semibold mb-4"} "Scratchpad")
        (portfolio.components.scratchpad/scratchpad)))))

;; ---------------------------------------------------------------------------
;; Main App with Routing
;; ---------------------------------------------------------------------------

(defn app []
  (e/client
    (let [page (e/atom :home)]
      
      ;; Simple hash-based routing
      (e/Effect
        (fn []
          (let [handle-nav (fn []
                             (let [hash (-> js/window .-location .-hash (clojure.string/replace #"^#" ""))]
                               (reset! page (keyword (or hash "home")))))]
            (add-watch page :nav handle-nav)
            (add-event-listener js/window "hashchange" handle-nav)
            (handle-nav)
            #(do
               (remove-watch page :nav)
               (remove-event-listener js/window "hashchange" handle-nav)))))
        
      (e/div
        (case @page
          :home [home-page]
          :lab [lab-page]
          :blog [blog-page]
          :inspector [inspector-page]
          [home-page])))))
