(ns portfolio.stores.site-mode
  "Site mode stores — navigation paradigm, feature flags, WIP banner.
   Electric atoms replacing Svelte stores."
  (:require [electric.compiler :as e]
            [clojure.string :as str]))

(set! *electric* true)

;; ---------------------------------------------------------------------------
;; Core Site State
;; ---------------------------------------------------------------------------

#?(:cljs (defonce !wip-mode (e/atom 0)))
#?(:cljs (defonce !site-mode (e/atom "multi-page")))
#?(:cljs (defonce !nav-paradigm (e/atom "sidebar")))
#?(:cljs (defonce !reader-override (e/atom nil)))
#?(:cljs (defonce !preview-mode (e/atom false)))
#?(:cljs (defonce !wip-banner-dismissed (e/atom false)))

;; ---------------------------------------------------------------------------
;; Parametric Configuration
;; ---------------------------------------------------------------------------

#?(:cljs (defonce !wip-params 
           (e/atom {:banner-message "WIP — WEBSITE IS UNDER MAINTENANCE"
                    :banner-position "top"
                    :banner-color "red"
                    :show-badge true
                    :badge-text "BETA"
                    :hide-experiments-on-full true
                    :block-sensitive-calls-on-preview true})))

;; ---------------------------------------------------------------------------
;; Derived Logic (Electric watches)
;; ---------------------------------------------------------------------------

(defn is-reader-mode? []
  (e/client
    (let [mode (e/watch !site-mode)
          override (e/watch !reader-override)]
      (or override (= mode "reader")))))

(defn effective-wip-config []
  (e/client
    (let [params (e/watch !wip-params)
          mode (e/watch !wip-mode)]
      (assoc params 
             :enabled (> mode 0)
             :full-block (= mode 2)))))

;; ---------------------------------------------------------------------------
;; Persistence (localStorage sync)
;; ---------------------------------------------------------------------------

(defn init-persistence! []
  (e/client
    (e/Effect
      (fn []
        ;; Load from localStorage
        (when-let [saved-wip (.getItem js/localStorage "wipMode")]
          (reset! !wip-mode (js/parseInt saved-wip 10)))
        (when-let [saved-nav (.getItem js/localStorage "navParadigm")]
          (reset! !nav-paradigm saved-nav))
        (when-let [saved-dismissed (.getItem js/localStorage "wipBannerDismissed")]
          (reset! !wip-banner-dismissed (= saved-dismissed "true")))
        
        ;; Subscribe to changes
        (add-watch !wip-mode :sync (fn [_ _ _ v] (.setItem js/localStorage "wipMode" (str v))))
        (add-watch !nav-paradigm :sync (fn [_ _ _ v] (.setItem js/localStorage "navParadigm" v)))
        (add-watch !wip-banner-dismissed :sync (fn [_ _ _ v] (.setItem js/localStorage "wipBannerDismissed" (str v))))
        
        #()))))

;; ---------------------------------------------------------------------------
;; Routing Helpers (Electric friendly)
;; ---------------------------------------------------------------------------

(defn redirect-to-hash [section-id]
  (e/client
    (set! (.-hash js/location) section-id)))
