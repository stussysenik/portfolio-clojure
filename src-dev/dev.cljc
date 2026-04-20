(ns dev
  (:require
   portfolio.main
   #?(:cljs [portfolio.ui.uix-sidecar :as uix-sidecar])

   #?(:clj [shadow.cljs.devtools.api :as shadow-cljs-compiler])
   #?(:clj [shadow.cljs.devtools.server :as shadow-cljs-compiler-server])
   #?(:clj [clojure.string :as str])
   #?(:clj [clojure.tools.logging :as log])

   #?(:clj [ring.adapter.jetty :as ring])
   #?(:clj [ring.util.response :as ring-response])
   #?(:clj [ring.middleware.params :refer [wrap-params]])
   #?(:clj [ring.middleware.resource :refer [wrap-resource]])
   #?(:clj [ring.middleware.content-type :refer [wrap-content-type]])
   #?(:clj [hyperfiddle.electric-ring-adapter3 :as electric-ring])

   #?(:clj [portfolio.runtime.options :as runtime-options])
   #?(:clj [portfolio.xtdb-node :as xtdb-node])))

(comment (-main))

#?(:clj
   (defn- ensure-shadow-watch! []
     (try
       (shadow-cljs-compiler-server/start!)
       (shadow-cljs-compiler/watch :dev)
       :started
       (catch clojure.lang.ExceptionInfo ex
         (if (str/includes? (ex-message ex) "shadow-cljs already running in project")
           (let [shadow-port (or (runtime-options/read-port-file ".shadow-cljs/http.port")
                                 9630)]
             (log/info (str "Reusing existing shadow-cljs instance at http://localhost:" shadow-port))
             :reused)
           (throw ex))))))

#?(:clj
   (defn -main [& args]
     (let [{:keys [port requested-port requested-by auto-selected?]}
           (runtime-options/resolve-port
             {:args args
              :default 8080
              :env-vars ["PORTFOLIO_PORT" "PORT"]
              :label "portfolio dev server"})]
       (log/info "Starting Electric compiler and server...")

       (when auto-selected?
         (log/warn (str "Port " requested-port " requested by " requested-by
                        " is busy; using " port " instead.")))

       (xtdb-node/init!)
       (ensure-shadow-watch!)

       (def server
         (ring/run-jetty
           (-> (fn [ring-request]
                 (-> (ring-response/resource-response "portfolio/index.dev.html" {:root "public"})
                   (ring-response/content-type "text/html")))
             (wrap-resource "public")
             (wrap-content-type)
             (electric-ring/wrap-electric-websocket
               (fn [ring-request] (portfolio.main/electric-boot ring-request)))
             (wrap-params))
           {:host "0.0.0.0" :port port :join? false
            :ws-idle-timeout (* 60 1000)
            :ws-max-binary-size (* 100 1024 1024)
            :ws-max-text-size (* 100 1024 1024)}))

       (log/info (str "=> http://0.0.0.0:" port)))))

(declare browser-process)
#?(:cljs
   (defn ^:dev/after-load ^:export -main []
     (set! browser-process
       ((portfolio.main/electric-boot nil)))
     (uix-sidecar/mount!)))

#?(:cljs
   (defn ^:dev/before-load stop! []
     (when browser-process (browser-process))
     (uix-sidecar/unmount!)
     (set! browser-process nil)))
