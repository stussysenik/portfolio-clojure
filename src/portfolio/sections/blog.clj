(ns portfolio.sections.blog
  (:require [electric.compiler :as e]
            [portfolio.sanity.client :as sanity]
            [portfolio.styles.theme :as theme]
            [portfolio.db.queries :as db]))

(set! *electric* true)

(defn sort-posts [posts]
  "Sorts blog posts by publishedAt date descending."
  (if posts
    (sort-by :publishedAt #(compare %2 %1) posts)
    []))

(defn get-all-tags [posts]
  "Extracts unique tags from all posts."
  (if posts
    (->> posts
         (mapcat :tags)
         (into #{})
         (sort)
         (vec))
    []))

(defn filter-posts-by-tag [posts tag]
  "Filters posts by a specific tag."
  (if (and posts tag)
    (filter (fn [post]
              (let [post-tags (set (or (:tags post) []))]
                (contains? post-tags tag)))
            posts)
    posts))

(defn get-posts-from-sanity []
  (e/server
    (sanity/get-all-posts)))

(defn blog-post-card [post]
  (e/client
    (e/div {:class "bg-gray-800 border border-gray-700 p-6 rounded-lg shadow-lg hover:border-gray-500 transition-colors mb-4"}
      (e/h3 {:class "text-xl font-bold text-white mb-2"} (:title post))
      (e/p {:class "text-gray-400 mb-4"} (:excerpt post))
      (e/div {:class "flex justify-between items-center"}
        (e/span {:class "text-xs text-gray-500"} (str "Published: " (:publishedAt post)))
        (e/div {:class "flex gap-2"}
          (e/client (e/for [tag (:tags post)]
                      (e/span {:class "px-2 py-1 bg-gray-900 border border-gray-700 text-[10px] text-gray-400 rounded uppercase tracking-tighter"}
                        tag))))))))

(defn blog-section []
  (e/client
    (let [posts-atom (e/atom nil)
          selected-tag (e/atom nil)]
      
      (e/Effect
        (fn []
          (e/server
            (reset! posts-atom (get-posts-from-sanity)))
          #()))
      
      (e/div {:class "blog-feed max-w-4xl mx-auto p-4"}
        (e/h2 {:class "text-4xl font-bold text-white mb-8 border-b border-gray-800 pb-4"} "Archive")
        
        (if-not @posts-atom
          (e/div {:class "text-center text-gray-500 animate-pulse"} "Loading posts from Sanity...")
          
          (let [all-posts (sort-posts @posts-atom)
                all-tags (get-all-tags all-posts)
                filtered-posts (filter-posts-by-tag all-posts @selected-tag)]
            
            (e/div {:class "mb-8 flex flex-wrap gap-2"}
              (e/button
                {:class (str "px-3 py-1 text-sm border transition-colors "
                             (if-not @selected-tag
                               "bg-white text-black border-white"
                               "bg-transparent text-gray-400 border-gray-700 hover:border-gray-500"))
                 :onClick #(reset! selected-tag nil)}
                "All")
              (e/client (e/for [tag all-tags]
                          (e/button
                            {:class (str "px-3 py-1 text-sm border transition-colors "
                                         (if (= @selected-tag tag)
                                           "bg-white text-black border-white"
                                           "bg-transparent text-gray-400 border-gray-700 hover:border-gray-500"))
                             :onClick #(reset! selected-tag tag)}
                            tag))))
            
            (e/div {:class "grid grid-cols-1 gap-4"}
              (e/client (e/for [post filtered-posts]
                          (blog-post-card post))))))))))
