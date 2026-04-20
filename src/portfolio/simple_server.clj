(ns portfolio.simple-server
  "Legacy static fallback server for verification only."
  (:require
   [ring.adapter.jetty :as jetty]
   [ring.middleware.content-type :refer [wrap-content-type]]
   [ring.middleware.resource :refer [wrap-resource]]
   [ring.util.response :as resp]
   [clojure.string :as str]))

(defn handler [request]
  (if (= "/" (:uri request))
    (resp/resource-response "index.html" {:root "public"})
    (resp/not-found "Not Found")))

(def app
  (-> handler
      (wrap-resource "public")
      (wrap-content-type)))

(defn -main [& args]
  (let [port (or (some-> args first Integer/parseInt) 3000)]
    (println (str "Starting legacy static verification fallback on port " port))
    (jetty/run-jetty app {:port port})))
