(ns build
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [shadow.cljs.devtools.api :as shadow]))

(def manifest-path
  "resources/public/portfolio/js/manifest.edn")

(def prod-html-path
  "resources/public/portfolio/index.prod.html")

(defn- prod-output-name []
  (let [manifest (-> manifest-path slurp edn/read-string)]
    (or (some (fn [module]
                (when (= :main (:module-id module))
                  (:output-name module)))
              manifest)
        (throw (ex-info "Unable to resolve :main output from shadow manifest"
                        {:manifest-path manifest-path})))))

(defn- rewrite-prod-html! []
  (let [output-name (prod-output-name)
        prod-html (slurp prod-html-path)
        rewritten (str/replace prod-html
                               #"/portfolio/js/[^\"']+\.js"
                               (str "/portfolio/js/" output-name))]
    (spit prod-html-path rewritten)
    (println "Synced production HTML to" output-name)))

(defn build-client [& args]
  (shadow/release :prod)
  (rewrite-prod-html!))

(defn -main [& _]
  (build-client))
