(ns portfolio.db.queries
  (:require [clojure.string :as str]
            #?(:clj [xtdb.api :as xt])
            #?(:clj [portfolio.xtdb-node :as xtdb-node])))

(defn- present-url? [value]
  (and (string? value)
       (not (str/blank? value))))

(defn- work-proof-items [work]
  [{:key :canonical
    :label "canonical"
    :complete? (present-url? (:canonical-url work))}
   {:key :preview
    :label "preview"
    :complete? (present-url? (:preview-url work))}
   {:key :embed
    :label "embed"
    :complete? (present-url? (:embed-url work))}])

(defn- work-actions [work]
  (vec
    (remove nil?
            [(when (present-url? (:canonical-url work))
               {:kind :canonical
                :label (or (:canonical-label work) "Visit site")
                :url (:canonical-url work)})
             (when (present-url? (:preview-url work))
               {:kind :preview
                :label (or (:preview-label work) "Preview deploy")
                :url (:preview-url work)})
             (when (present-url? (:embed-url work))
               {:kind :embed
                :label (or (:embed-label work) "Open live demo")
                :url (:embed-url work)})])))

(defn- normalize-work [work]
  (let [legacy-url (get-in work [:links 0 :url])
        canonical-url (or (:canonical-url work) legacy-url)
        embed-url (:embed-url work)
        preview-url (:preview-url work)
        notes (or (:notes work) (:embed-note work))
        embed-mode (or (:embed-mode work)
                       (cond
                         (present-url? embed-url) :inline
                         (present-url? preview-url) :preview
                         (present-url? canonical-url) :external
                         :else :none))
        proof-items (work-proof-items (assoc work :canonical-url canonical-url))
        proof-score (count (filter :complete? proof-items))]
    (assoc work
           :canonical-url canonical-url
           :preview-url preview-url
           :embed-url embed-url
           :embed-mode embed-mode
           :notes notes
           :embed-note notes
           :actions (work-actions (assoc work
                                         :canonical-url canonical-url
                                         :preview-url preview-url
                                         :embed-url embed-url))
           :primary-url (or canonical-url preview-url embed-url)
           :embed-available? (= embed-mode :inline)
           :proof-items proof-items
           :proof-score proof-score
           :proof-total (count proof-items))))

#?(:clj
   (do
     (declare get-works)

     (defn db
       ([] (xt/db (xtdb-node/get-node)))
       ([valid-time] (xt/db (xtdb-node/get-node) valid-time)))

     (defn q
       ([query] (xt/q (db) query))
       ([query & args] (apply xt/q (db) query args)))

     (defn submit-tx [tx-ops]
       (let [node (xtdb-node/get-node)
             ops (if (vector? (first tx-ops)) tx-ops [tx-ops])
             tx (xt/submit-tx node ops)]
         (xt/await-tx node tx)
         tx))

     (defn- entity [id]
       (xt/entity (db) id))

     (defn- docs-by-kind [kind]
       (let [snapshot (db)]
         (->> (xt/q snapshot
                    '{:find [e]
                      :in [kind]
                      :where [[e :content/kind kind]]}
                    kind)
              (map first)
              (map #(xt/entity snapshot %))
              (remove nil?))))

     (defn- count-by-kind [kind]
       (count (docs-by-kind kind)))

     (defn get-profile []
       (:content/data (entity :content/profile)))

     (defn get-hero []
       (:content/data (entity :content/hero)))

     (defn get-cv-data []
       (:content/data (entity :content/cv)))

     (defn get-gifts []
       (:content/data (entity :content/gifts)))

     (defn get-os-facts []
       (:facts (entity :content/os)))

     (defn get-topology-art []
       (:topology-art (entity :content/topology)))

     (defn get-system-config []
       (entity :content/system))

     (defn get-portfolio-items []
       (get-works))

     (defn get-works []
       (->> (docs-by-kind :work)
            (sort-by :content/order)
            (map normalize-work)
            vec))

     (defn get-blog-posts []
       (->> (docs-by-kind :blog-post)
            (sort-by :publishedAt #(compare %2 %1))
            vec))

     (defn get-talks []
       (->> (docs-by-kind :talk)
            (sort-by :date #(compare %2 %1))
            vec))

     (defn get-likes []
       (->> (docs-by-kind :like)
            (sort-by :content/order)
            vec))

     (defn get-process-steps []
       (->> (docs-by-kind :process-step)
            (sort-by :content/order)
            vec))

     (defn get-labs []
       (->> (docs-by-kind :lab)
            (sort-by :content/order)
            vec))

     (defn get-academia []
       (->> (docs-by-kind :paper)
            (sort-by :year #(compare %2 %1))
            vec))

     (defn get-gallery-items []
       (->> (docs-by-kind :gallery-item)
            (sort-by :content/order)
            vec))

     (defn get-runtime-summary []
       (let [node (xtdb-node/get-node)
             system (get-system-config)]
         {:system/version (:system/version system)
          :system/runtime (:system/runtime system)
          :system/status (:system/status system)
          :entity-count (count (q '{:find [e] :where [[e :content/kind _]]}))
          :kinds {:works (count-by-kind :work)
                  :blog-posts (count-by-kind :blog-post)
                  :talks (count-by-kind :talk)
                  :labs (count-by-kind :lab)
                  :gallery (count-by-kind :gallery-item)
                  :papers (count-by-kind :paper)}
          :xtdb/status (xt/status node)})))

   :cljs
   (do
     (defn db
       [& _]
       nil)

     (defn q
       [& _]
       [])

     (defn submit-tx
       [& _]
       nil)

     (defn get-profile []
       nil)

     (defn get-hero []
       nil)

     (defn get-cv-data []
       nil)

     (defn get-gifts []
       nil)

     (defn get-os-facts []
       [])

     (defn get-topology-art []
       "")

     (defn get-system-config []
       nil)

     (defn get-portfolio-items []
       [])

     (defn get-works []
       [])

     (defn get-blog-posts []
       [])

     (defn get-talks []
       [])

     (defn get-likes []
       [])

     (defn get-process-steps []
       [])

     (defn get-labs []
       [])

     (defn get-academia []
       [])

     (defn get-gallery-items []
       [])

     (defn get-runtime-summary []
       {:kinds {}
        :entity-count 0})))
