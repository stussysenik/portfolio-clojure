(ns portfolio.db.queries
  (:require [xtdb.api :as xt] [portfolio.system :refer [get-node]]))

(defn q [query & opts]
  (let [node (get-node)] (apply xt/q node query opts)))

(defn submit-tx [tx-data]
  (let [node (get-node)]
    (xt/submit-tx node [tx-data])
    (xt/await-tx node (xt/latest-submitted-tx node))))

;; Portfolio Items
(defn get-portfolio-items [& [at]]
  (if at
    (q '{:find [(pull item [*])] 
         :where [[item :portfolio/item]] 
         :order-by [[item :item/order :asc]]
         :valid-time {:at ?at}}
       {:args {:?at at}})
    (q '{:find [(pull item [*])] :where [[item :portfolio/item]] :order-by [[item :item/order :asc]]})))

(defn get-portfolio-item [slug]
  (first (q '{:find [(pull item [*])] :where [[item :portfolio/item] [item :item/slug slug]]} {:in [slug]})))

;; Blog Posts
(defn get-blog-posts []
  (q '{:find [(pull post [*])] :where [[post :blog/post]] :order-by [[post :post/published-at :desc]]}))

(defn get-blog-post [slug]
  (first (q '{:find [(pull post [*])] :where [[post :blog/post] [post :post/slug slug]]} {:in [slug]})))

;; CV
(defn get-cv-data []
  (first (q '{:find [(pull cv [*])] :where [[cv :cv/id :main]]})))

;; Hero Config
(defn get-hero-config []
  (first (q '{:find [(pull cfg [*])] :where [[cfg :config/type :hero]]})))

;; System Config
(defn get-system-config []
  (first (q '{:find [(pull cfg [*])] :where [[cfg :config/type :system]]})))

;; Works
(defn get-works [& [at]]
  (if at
    (q '{:find [(pull work [*])] 
         :where [[work :work/type]] 
         :order-by [[work :work/order :asc]]
         :valid-time {:at ?at}} 
       {:args {:?at at}})
    (q '{:find [(pull work [*])] 
         :where [[work :work/type]] 
         :order-by [[work :work/order :asc]]})))

;; Gallery
(defn get-gallery-items []
  (q '{:find [(pull item [*])] :where [[item :gallery/item]] :order-by [[item :gallery/order :asc]]}))

;; Time Travel
(defn get-portfolio-as-of [date]
  (q '{:find [(pull item [*])] :where [[item :portfolio/item]] :valid-time [vt :in date :only date]} {:in [date]}))

;; Notes
(defn get-all-notes []
  (q '{:find [(pull note [*])] :where [[note :note/id]] :order-by [[note :note/created-at :desc]]}))

(defn get-notes-by-position [x y z tolerance]
  (q '{:find [(pull note [*])]
       :where [[note :note/x note-x] [note :note/y note-y] [note :note/z note-z]
               [(<= (Math/abs (- note-x x)) tolerance)]
               [(<= (Math/abs (- note-y y)) tolerance)]
               [(<= (Math/abs (- note-z z)) tolerance)]]}
     {:in [x y z tolerance]}))
