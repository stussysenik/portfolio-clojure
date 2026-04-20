(ns portfolio.stores.controls
  "Control theory stores — depth, theme, physics, embellishments.
   Electric atoms replacing Svelte stores."
  (:require [electric.compiler :as e]))

(set! *electric* true)

;; ---------------------------------------------------------------------------
;; Constants
;; ---------------------------------------------------------------------------

(def depth-levels ["5-min" "15-min" "full"])
(def theme-modes ["minimalist" "brutalist" "night-vision"])
(def physics-modes ["frictionless" "spring" "string"])

(def parallax-multipliers {:spring 0.1 :frictionless 0 :string 0.25})
(def scroll-behaviors {:spring "smooth" :frictionless "auto" :string "smooth"})

;; ---------------------------------------------------------------------------
;; State
;; ---------------------------------------------------------------------------

#?(:cljs (defonce !depth (e/atom "5-min")))
#?(:cljs (defonce !theme (e/atom "minimalist")))
#?(:cljs (defonce !physics (e/atom "spring")))
#?(:cljs (defonce !embellishments (e/atom true)))

;; ---------------------------------------------------------------------------
;; Derived Helpers
;; ---------------------------------------------------------------------------

(defn get-parallax-multiplier []
  (e/client
    (let [mode (e/watch !physics)]
      (get parallax-multipliers (keyword mode) 0.1))))

(defn get-scroll-behavior []
  (e/client
    (let [mode (e/watch !physics)]
      (get scroll-behaviors (keyword mode) "smooth"))))

(defn is-screen-pass? [] (e/client (= (e/watch !depth) "5-min")))
(defn is-deep-dive? [] (e/client (= (e/watch !depth) "15-min")))
(defn is-full-archive? [] (e/client (= (e/watch !depth) "full")))

(defn is-night-vision? [] (e/client (= (e/watch !theme) "night-vision")))
(defn is-brutalist? [] (e/client (= (e/watch !theme) "brutalist")))

(defn is-fluid-string? [] (e/client (= (e/watch !physics) "string")))
(defn is-frictionless? [] (e/client (= (e/watch !physics) "frictionless")))

;; ---------------------------------------------------------------------------
;; Persistence
;; ---------------------------------------------------------------------------

(defn init-persistence! []
  (e/client
    (e/Effect
      (fn []
        (when-let [v (.getItem js/localStorage "controlsDepth")] (reset! !depth v))
        (when-let [v (.getItem js/localStorage "controlsTheme")] (reset! !theme v))
        (when-let [v (.getItem js/localStorage "controlsPhysics")] (reset! !physics v))
        (when-let [v (.getItem js/localStorage "controlsEmbellishments")] (reset! !embellishments (= v "true")))
        
        (add-watch !depth :sync (fn [_ _ _ v] (.setItem js/localStorage "controlsDepth" v)))
        (add-watch !theme :sync (fn [_ _ _ v] (.setItem js/localStorage "controlsTheme" v)))
        (add-watch !physics :sync (fn [_ _ _ v] (.setItem js/localStorage "controlsPhysics" v)))
        (add-watch !embellishments :sync (fn [_ _ _ v] (.setItem js/localStorage "controlsEmbellishments" (str v))))
        #()))))
