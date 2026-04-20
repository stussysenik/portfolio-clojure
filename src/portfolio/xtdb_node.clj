(ns portfolio.xtdb-node
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.tools.logging :as log]
            [portfolio.db.seeds :as seeds]
            [xtdb.api :as xt]))

(defonce !node (atom nil))

(declare init!)

(defn started? []
  (some? @!node))

(defn get-node []
  (or @!node
      (init!)))

(defn status []
  (when-let [node @!node]
    (xt/status node)))

(defn- config-for-root [root-dir]
  (-> (slurp (io/file "xtdb.edn"))
      edn/read-string
      (assoc-in [:xtdb/index-store :kv-store :db-dir] (str root-dir "/index-store"))
      (assoc-in [:xtdb/document-store :kv-store :db-dir] (str root-dir "/document-store"))
      (assoc-in [:xtdb/tx-log :kv-store :db-dir] (str root-dir "/tx-log"))))

(defn- lock-error? [ex]
  (boolean
    (some (fn [cause]
            (let [message (or (ex-message cause) "")]
              (or (str/includes? message "Resource temporarily unavailable")
                  (str/includes? message "/LOCK"))))
          (take-while some? (iterate ex-cause ex)))))

(defn- fallback-root-dir []
  (str "data/xtdb-fallback/"
       (System/currentTimeMillis)))

(defn- start-node! [root-dir]
  (io/make-parents (io/file root-dir ".keep"))
  (xt/start-node (config-for-root root-dir)))

(defn init! []
  (or @!node
      (let [root-dir (or (System/getenv "PORTFOLIO_XTDB_DIR") "data/xtdb")
            node (try
                   (start-node! root-dir)
                     (catch Exception ex
                     (if (lock-error? ex)
                       (let [fallback-dir (fallback-root-dir)]
                         (log/warn (str "XTDB root " root-dir " is locked; falling back to " fallback-dir))
                         (start-node! fallback-dir))
                       (throw ex))))]
        (reset! !node node)
        (seeds/seed! node)
        (log/info "XTDB started with seeded public content")
        node)))

(defn stop! []
  (when-let [node @!node]
    (.close ^java.io.Closeable node)
    (reset! !node nil)
    (log/info "XTDB stopped")))
