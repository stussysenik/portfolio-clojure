(ns portfolio.sections.gallery
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]))

(set! *electric* true)

(defn is-video [item]
  (let [mux-id (:muxPlaybackId item)
        url (or (:fullUrl item) (:thumbnailUrl item) "")]
    (or (not (nil? mux-id))
        (let [ext (-> url (.split ".") last (.toLowerCase))]
          (contains? #{"mp4" "webm" "mov" "avi"} ext)))))

(defn filter-items [items active-filter]
  (if (= active-filter "all")
    items
    (filter (fn [item]
              (let [cat (:gallery/category item)]
                (= cat active-filter)))
            items)))

(defn get-gallery-items-from-db []
  (e/server
    (db/get-gallery-items)))

(defn gallery-item-card [item]
  (e/client
    (e/div {:class "gallery-item group relative overflow-hidden rounded-lg bg-gray-900 border border-gray-800 transition-all hover:border-gray-500"}
      (if (is-video item)
        (e/div {:class "aspect-video bg-black flex items-center justify-center"}
          (e/span {:class "text-gray-500"} "Video Placeholder"))
        (e/img {:src (:gallery/imageUrl item)
                :alt (:gallery/title item)
                :class "w-full h-auto grayscale hover:grayscale-0 transition-all duration-500"}))
      
      (e/div {:class "absolute inset-0 bg-gradient-to-t from-black/80 to-transparent opacity-0 group-hover:opacity-100 transition-opacity p-4 flex flex-col justify-end"}
        (e/h3 {:class "text-white font-bold"} (:gallery/title item))
        (e/span {:class "text-gray-400 text-xs uppercase"} (:gallery/category item))))))

(defn gallery-section []
  (e/client
    (let [items-atom (e/atom nil)
          active-filter (e/atom "all")]
      
      (e/Effect
        (fn []
          (e/server
            (reset! items-atom (get-gallery-items-from-db)))
          #()))
      
      (e/div {:class "gallery-section max-w-6xl mx-auto p-4"}
        (e/div {:class "flex justify-between items-end mb-8 border-b border-gray-800 pb-4"}
          (e/h2 {:class "text-4xl font-bold text-white"} "Gallery")
          
          (e/div {:class "flex gap-4"}
            (e/client (e/for [filter-name ["all" "motion" "design" "art"]]
                        (e/button
                          {:class (str "text-xs uppercase tracking-widest transition-colors "
                                       (if (= @active-filter filter-name)
                                         "text-white"
                                         "text-gray-600 hover:text-gray-400"))
                           :onClick #(reset! active-filter filter-name)}
                          filter-name)))))
        
        (if-not @items-atom
          (e/div {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"}
            (e/client (e/for [_ (range 6)]
                        (e/div {:class "aspect-square bg-gray-900 border border-gray-800 animate-pulse rounded-lg"}))))
          
          (let [filtered (filter-items @items-atom @active-filter)]
            (e/div {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"}
              (e/client (e/for [item filtered]
                          (gallery-item-card item))))))))))
