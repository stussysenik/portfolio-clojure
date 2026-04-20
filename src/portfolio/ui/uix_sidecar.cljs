(ns portfolio.ui.uix-sidecar
  (:require [portfolio.ui.uix-runtime :as uix-runtime]))

(defonce !cleanup (atom nil))

(declare unmount!)

(defn- ensure-container! []
  (or (.getElementById js/document "uix-sidecar-root")
      (let [el (.createElement js/document "div")]
        (set! (.-id el) "uix-sidecar-root")
        (.setAttribute el "style" "position:fixed;left:16px;bottom:16px;z-index:60;width:min(360px,calc(100vw - 32px));")
        (.appendChild (.-body js/document) el)
        el)))

(defn mount! []
  (unmount!)
  (let [el (ensure-container!)]
    (reset! !cleanup
            (uix-runtime/mount!
              el
              {:runtime "Electric + UIx sidecar"
               :entity-count 1
               :kinds {:electric 1 :uix 1 :xtdb 1}}))))

(defn unmount! []
  (when-let [cleanup @!cleanup]
    (cleanup)
    (reset! !cleanup nil)))
