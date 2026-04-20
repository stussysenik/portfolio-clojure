(ns portfolio.db.seeds
  (:require [portfolio.db.queries :as db]
            [xtdb.api :as xt]))

(def initial-data
  [;; Hero Config
   {:xt/id :hero-config
    :config/type :hero
    :hero/title "Designer's OS"
    :hero/tagline "Exploring the intersection of design, code, and spatial computing."
    :hero/show-donut true}
   
   ;; CV Data
   {:xt/id :main-cv
    :cv/id :main
    :cv/name "Stus Sy Senik"
    :cv/title "Design Engineer"
    :cv/bio "Building tools for thought and spatial interfaces."
    :cv/location "Berlin, Germany"}
   
   ;; Some Works
   {:xt/id :work-1
    :work/type :project
    :work/title "Electric Portfolio"
    :work/description "A bitemporal portfolio built with Electric Clojure and XTDB."
    :work/order 1
    :item/slug "electric-portfolio"
    :portfolio/item true}
   
   {:xt/id :work-2
    :work/type :project
    :work/title "Spatial Notes"
    :work/description "3D annotations in a collaborative space."
    :work/order 2
    :item/slug "spatial-notes"
    :portfolio/item true}
   
   ;; System Config
   {:xt/id :system-config
    :config/type :system
    :system/version "2.0.0"
    :system/mode :development}])

(defn seed! []
  (doseq [item initial-data]
    (db/submit-tx [:put item])))
