(ns prod
  (:require
   portfolio.main
   #?(:cljs [portfolio.ui.uix-sidecar :as uix-sidecar])

   #?(:clj [clojure.tools.logging :as log])
   #?(:clj [ring.adapter.jetty :as ring])
   #?(:clj [ring.util.response :as ring-response])
   #?(:clj [ring.middleware.params :refer [wrap-params]])
   #?(:clj [ring.middleware.resource :refer [wrap-resource]])
   #?(:clj [ring.middleware.content-type :refer [wrap-content-type]])
   #?(:clj [ring.middleware.not-modified :refer [wrap-not-modified]])
   #?(:clj [hyperfiddle.electric-ring-adapter3 :as electric-ring])
   #?(:clj [portfolio.runtime.options :as runtime-options])
   #?(:clj [portfolio.xtdb-node :as xtdb-node])
   #?(:cljs [hyperfiddle.electric-client3 :as electric-client])))

#?(:clj
   (defn -main [& args]
     (let [{:keys [port requested-port requested-by auto-selected?]}
           (runtime-options/resolve-port
             {:args args
              :default 8080
              :env-vars ["PORTFOLIO_PORT" "PORT"]
              :label "portfolio prod server"})]
       (when auto-selected?
         (log/warn (str "Port " requested-port " requested by " requested-by
                        " is busy; using " port " instead.")))

       (xtdb-node/init!)

       (ring/run-jetty
         (-> (fn [ring-request]
               (-> (ring-response/resource-response "portfolio/index.prod.html" {:root "public"})
                 (ring-response/content-type "text/html")))
           (wrap-resource "public")
           (wrap-content-type)
           (wrap-not-modified)
           (electric-ring/wrap-electric-websocket
             (fn [ring-request] (portfolio.main/electric-boot ring-request)))
           (wrap-params))
         {:host "0.0.0.0" :port port :join? false
          :ws-idle-timeout (* 60 1000)
          :ws-max-binary-size (* 100 1024 1024)
          :ws-max-text-size (* 100 1024 1024)})

       (log/info (str "=> http://0.0.0.0:" port)))))

#?(:cljs
   (defn ^:export -main []
     (uix-sidecar/mount!)
     ((electric-client/reload-when-stale
        (portfolio.main/electric-boot nil)))))
