(ns portfolio.system
  "Main system entry point - Electric Clojure + XTDB server"
  (:require
   [electric.compiler :as e]
   [xtdb.api :as xt]
   [clojure.java.io :as io]
   [clojure.edn :as edn]
   [clojure.tools.logging :as log]
   [environ.core :refer [env]]
   [portfolio.db.seeds :as seeds]))

;; ---------------------------------------------------------------------------
;; XTDB Node Setup
;; ---------------------------------------------------------------------------

(defonce xtdb-node
  (delay
    (let [config (-> "xtdb.edn" slurp edn/read-string :xtdb :node)
          node (xt/start-node config)]
      (log/info "XTDB node started with config:" config)
      node)))

(defn get-node [] @xtdb-node)

;; ---------------------------------------------------------------------------
;; Electric Server
;; ---------------------------------------------------------------------------

(defn load-env []
  {:port (or (some-> env :port Integer/parseInt) 3000)
   :host (or env :host "0.0.0.0")})

(defn start-electric-server []
  (let [config (-> "electric.edn" slurp edn/read-string :electric)
        port (:port (load-env))]
    (log/info "Starting Electric server on port" port "with config:" config)
    
    ;; Initialize XTDB schema
    (let [node (get-node)
          schema (-> "xtdb.edn" slurp edn/read-string :xtdb :initial-schema)]
      (doseq [tx schema]
        (xt/submit-tx node [tx]))
      (log/info "XTDB schema initialized"))
    
    ;; Seed data
    (seeds/seed!)
    (log/info "Database seeded")
    
    ;; Start Electric
    (e/serve! config)
    
    (log/info "Electric server running on port" (e/get-port))
    
    ;; Return server info
    {:server :running
     :port (e/get-port)
     :xtdb (get-node)}))

;; ---------------------------------------------------------------------------
;; Main Entry Point
;; ---------------------------------------------------------------------------

(defn -main [& args]
  (start-electric-server))

;; For REPL development
(comment
  (start-electric-server)
  (def node (get-node))
  (xt/q node '{:find [e] :where [[e :portfolio/item]]})
  )