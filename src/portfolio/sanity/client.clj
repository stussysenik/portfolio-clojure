(ns portfolio.sanity.client
  "Sanity.io CMS client for blog content")

(def sanity-project "stussysenik")
(def sanity-dataset "production")
(def sanity-token (System/getenv "SANITY_TOKEN"))

(defn fetch-groq [query & {:keys [params token] :or {token sanity-token}}]
  "Execute GROQ query against Sanity API"
  (let [url (str "https://" sanity-project ".api.sanity.io/v2024-01-01/data/query/" sanity-dataset
                   "?query=" (java.net.URLEncoder/encode query))
        headers {"Authorization" (str "Bearer " token)
                 "Content-Type" "application/json"}
        connection (-> (java.net.URI. url)
                       (java.net.HttpURLConnection.)
                       ((fn [conn] (doseq [[k v] headers] (.setRequestProperty conn k v)) conn)))]
    
    (try
      (let [response (with-open [stream (.getInputStream connection)]
                       (slurp stream))]
        (:result (read-string response)))
      (catch Exception e
        (println "Sanity query failed:" (.getMessage e))
        nil))))

;; Sample queries
(defn get-all-posts []
  (fetch-groq '*[_type == "post"]{title, slug, excerpt, publishedAt, tags}'))

(defn get-post [slug]
  (first (fetch-groq (str "*[slug.current == '" slug "']{title, slug, body, publishedAt, tags}"))))
