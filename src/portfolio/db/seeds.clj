(ns portfolio.db.seeds
  (:require [clojure.string :as str]
            [portfolio.data.public-content :as content]
            [xtdb.api :as xt]))

(def gallery-items
  [{:title "Abstract Motion"
    :category "motion"
    :imageUrl "https://picsum.photos/seed/motion1/800/600"}
   {:title "Brutalist Forms"
    :category "design"
    :imageUrl "https://picsum.photos/seed/design1/800/600"}
   {:title "System Sculpture"
    :category "art"
    :imageUrl "https://picsum.photos/seed/art1/800/600"}
   {:title "Digital Garden"
    :category "design"
    :imageUrl "https://picsum.photos/seed/garden1/800/600"}
   {:title "Waveform Study"
    :category "motion"
    :imageUrl "https://picsum.photos/seed/wave1/800/600"}
   {:title "Chromatic Field"
    :category "art"
    :imageUrl "https://picsum.photos/seed/chroma1/800/600"}])

(defn- slugify [value]
  (-> value
      str
      str/lower-case
      (str/replace #"[^a-z0-9]+" "-")
      (str/replace #"(^-+|-+$)" "")))

(defn- content-id [prefix value]
  (keyword "content" (str prefix "-" (slugify value))))

(defn- singleton-docs []
  [{:xt/id :content/profile
    :content/kind :profile
    :content/data content/profile}
   {:xt/id :content/hero
    :content/kind :hero
    :content/data content/hero}
   {:xt/id :content/cv
    :content/kind :cv
    :content/data content/cv}
   {:xt/id :content/gifts
    :content/kind :gifts
    :content/data content/gifts}
   {:xt/id :content/os
    :content/kind :os
    :facts (conj (vec content/os-facts)
                 ["UIx" "Embedded React sidecar mounted inside the Electric shell"])}
   {:xt/id :content/topology
    :content/kind :topology
    :topology-art content/topology-art}
   {:xt/id :content/system
    :content/kind :system
    :system/version "2026.04-homecoming"
    :system/runtime "Electric + XTDB + Tailwind + Garden + UIx"
    :system/status "Shippable local stack"
    :system/updated-at #inst "2026-04-20T00:00:00.000-00:00"}])

(defn- works-docs []
  (map-indexed
    (fn [idx work]
      (assoc work
             :xt/id (content-id "work" (or (:slug work) (:title work)))
             :content/kind :work
             :content/order idx))
    content/sorted-works))

(defn- blog-docs []
  (map-indexed
    (fn [idx post]
      (assoc post
             :xt/id (content-id "blog" (:slug post))
             :content/kind :blog-post
             :content/order idx))
    content/blog-posts))

(defn- talks-docs []
  (map-indexed
    (fn [idx talk]
      (assoc talk
             :xt/id (content-id "talk" (:title talk))
             :content/kind :talk
             :content/order idx))
    content/talks))

(defn- likes-docs []
  (map-indexed
    (fn [idx like]
      (assoc like
             :xt/id (content-id "like" (:title like))
             :content/kind :like
             :content/order idx))
    content/likes))

(defn- process-docs []
  (map-indexed
    (fn [idx step]
      (assoc step
             :xt/id (content-id "process" (:title step))
             :content/kind :process-step
             :content/order idx))
    content/process-steps))

(defn- labs-docs []
  (map-indexed
    (fn [idx lab]
      (assoc lab
             :xt/id (content-id "lab" (:title lab))
             :content/kind :lab
             :content/order idx))
    content/labs))

(defn- academia-docs []
  (map-indexed
    (fn [idx paper]
      (assoc paper
             :xt/id (content-id "paper" (:title paper))
             :content/kind :paper
             :content/order idx))
    content/academia))

(defn- gallery-docs []
  (map-indexed
    (fn [idx item]
      (assoc item
             :xt/id (content-id "gallery" (:title item))
             :content/kind :gallery-item
             :content/order idx))
    gallery-items))

(defn all-docs []
  (vec
    (concat
      (singleton-docs)
      (works-docs)
      (blog-docs)
      (talks-docs)
      (likes-docs)
      (process-docs)
      (labs-docs)
      (academia-docs)
      (gallery-docs))))

(defn seed! [node]
  (let [tx (xt/submit-tx node (mapv (fn [doc] [::xt/put doc]) (all-docs)))]
    (xt/await-tx node tx)
    tx))
