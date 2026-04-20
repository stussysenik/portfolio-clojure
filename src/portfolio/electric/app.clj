(ns portfolio.electric.app
  {:electric true}
  (:require
   [electric.compiler :as e]
   [portfolio.db.queries :as db]
   [portfolio.sections.registry :as sections]
   [clojure.core :as c]))

;; Enable Electric compiler for this namespace
(set! *electric* true)

;; ---------------------------------------------------------------------------
;; Page Components
;; ---------------------------------------------------------------------------

(defn home-page []
  (e/client
    (let [page-state (e/atom :loading)]
      (e/Effect
        (fn []
          (e/server
            (let [items (db/get-portfolio-items)
                  hero-config (sections/get-section "hero")]
              (reset! page-state {:items items :hero hero-config})))
          #()))
      
      (e/div {:class "min-h-screen bg-gray-900 text-white"}
        (case @page-state
          :loading (e/div {:class "loading"} "Loading...")
          _ (let [{:keys [items hero]} @page-state]
              (e/div
                ;; Hero Section
                (e/div {:class "hero-section"}
                  (e/h1 {:class "text-4xl"} (:label hero)))
                
                ;; Portfolio Grid
                (e/div {:class "grid grid-cols-3 gap-4 mt-8"}
                  (e/for [item items]
                    (e/div {:class "item-card bg-gray-800 p-4 rounded" :key (or (:id item) (:slug item))}
                      (e/h3 (:title item))
                      (e/p (:description item)))))))))))

(defn inspector-page []
  (e/client
    (e/div {:class "inspector-page"}
      (e/h1 "Inspector")
      (e/p "View raw data and edit the system")
      
      (e/div {:class "data-viewer"}
        (e/h2 "Portfolio Items")
        (e/server
          (let [items (db/get-portfolio-items)]
            (e/pre (pr-str items)))))))

(defn lab-page []
  (e/client
    (e/div {:class "lab-page"}
      (e/h1 "The Lab")
      (e/p "Experimental playground")
      
      (e/div {:class "experiments"}
        (e/h2 "WebGPU Test")
        (e/div {:id "webgpu-canvas" :class "w-full h-96 bg-gray-800"})))))

;; ---------------------------------------------------------------------------
;; Main App with Routing
;; ---------------------------------------------------------------------------

(defn app []
  (e/client
    (let [page (e/atom :home)]
      
      (e/Effect
        (fn []
          (let [handle-nav (fn []
                             (let [hash (-> js/window .-location .-hash (clojure.string/replace #"^#" ""))]
                               (reset! page (keyword (or hash "home")))))]
            (add-watch page :nav handle-nav)
            (.addEventListener js/window "hashchange" handle-nav)
            (handle-nav)
            #(do
               (remove-watch page :nav)
               (.removeEventListener js/window "hashchange" handle-nav)))))
        
      (e/div
        (case @page
          :home [home-page]
          :lab [lab-page]
          :inspector [inspector-page]
          [home-page])))))
