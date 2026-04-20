(ns portfolio.main
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.ui.os-shell :as shell]))

(e/defn Main [ring-request]
  (e/client
    (binding [dom/node js/document.body]
      (shell/OsShell))))

(defn electric-boot [ring-request]
  #?(:clj  (e/boot-server {} Main (e/server ring-request))
     :cljs (e/boot-client {} Main (e/server (e/amb)))))

#?(:clj
   (defn -main [& _]
     (println "portfolio.main is not a standalone server entrypoint.")
     (println "Use ./bin/dev, ./bin/prod, clojure -M:dev -m dev, or clojure -M:prod -m prod.")))
