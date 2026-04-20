(ns portfolio.runtime.options
  (:require [clojure.java.io :as io]
            [clojure.string :as str])
  (:import (java.net BindException InetSocketAddress ServerSocket)))

(def ^:private default-port-search-window 25)

(defn- parse-port [source value]
  (let [trimmed (some-> value str str/trim)]
    (when (str/blank? trimmed)
      (throw (ex-info (str source " requires a port value")
                      {:source source
                       :value value})))
    (let [port (try
                 (Integer/parseInt trimmed)
                 (catch NumberFormatException _
                   (throw (ex-info (str source " must be an integer port")
                                   {:source source
                                    :value value}))))]
      (when-not (<= 1 port 65535)
        (throw (ex-info (str source " must be between 1 and 65535")
                        {:source source
                         :value value
                         :port port})))
      port)))

(defn- cli-port [args]
  (loop [[arg next-arg & more] args]
    (cond
      (nil? arg)
      nil

      (= arg "--port")
      {:source "--port"
       :value next-arg}

      (str/starts-with? arg "--port=")
      {:source "--port"
       :value (subs arg 7)}

      (and (not (str/starts-with? arg "-"))
           (re-matches #"\d+" arg))
      {:source "argv"
       :value arg}

      :else
      (recur (cons next-arg more)))))

(defn- env-port [env-vars]
  (some (fn [env-var]
          (when-let [value (System/getenv env-var)]
            (when-not (str/blank? value)
              {:source (str "$" env-var)
               :value value})))
        env-vars))

(defn port-available? [port]
  (try
    (with-open [socket (ServerSocket.)]
      (.setReuseAddress socket true)
      (.bind socket (InetSocketAddress. "0.0.0.0" port))
      true)
    (catch BindException _
      false)))

(defn- next-available-port [requested-port]
  (some (fn [candidate]
          (when (port-available? candidate)
            candidate))
        (range (inc requested-port)
               (+ requested-port default-port-search-window 1))))

(defn resolve-port [{:keys [args default env-vars label strict?]
                     :or {label "server"}}]
  (let [{:keys [source value]}
        (or (cli-port args)
            (env-port env-vars))
        requested-port
        (if value
          (parse-port source value)
          default)
        port
        (cond
          (port-available? requested-port)
          requested-port

          strict?
          (throw (ex-info (str label " port is already in use")
                          {:label label
                           :port requested-port
                           :source (or source "default")}))

          :else
          (or (next-available-port requested-port)
              (throw (ex-info (str "Could not find an open port for " label)
                              {:label label
                               :port requested-port
                               :source (or source "default")}))))]
    {:port port
     :requested-port requested-port
     :requested-by (or source (str "default " default))
     :auto-selected? (not= port requested-port)}))

(defn read-port-file [path]
  (let [file (io/file path)]
    (when (.exists file)
      (parse-port (.getPath file) (slurp file)))))
