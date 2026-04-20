(ns portfolio.styles.theme
  (:gen-class)
  (:require [clojure.java.io :as io]
            [garden.core :as garden]
            [garden.stylesheet :refer [at-media]]
            [garden.units :refer [px]]))

(def output-path "resources/public/garden.css")

(def styles
  [[:root
    {"--garden-accent" "#44D62C"
     "--garden-accent-soft" "rgba(68, 214, 44, 0.14)"
     "--garden-border" "rgba(255, 255, 255, 0.10)"
     "--garden-panel" "rgba(8, 8, 8, 0.94)"
     "--garden-shadow" "0 24px 80px rgba(0, 0, 0, 0.35)"}]

   [:.garden-card
    {:border (str (px 1) " solid var(--garden-border)")
     :background "linear-gradient(180deg, rgba(255,255,255,0.03), rgba(255,255,255,0.01))"
     :box-shadow "var(--garden-shadow)"}]

   [:.garden-stack-grid
    {:display :grid
     :gap (px 12)
     :grid-template-columns "repeat(2, minmax(0, 1fr))"}]

   [:.garden-runtime-chip
    {:display :inline-flex
     :align-items :center
     :gap (px 6)
     :padding (str (px 4) " " (px 10))
     :border-radius (px 999)
     :border (str (px 1) " solid rgba(68, 214, 44, 0.35)")
     :background "var(--garden-accent-soft)"
     :color "#d9ffd3"
     :font-family "\"JetBrains Mono\", monospace"
     :font-size (px 10)
     :letter-spacing "0.18em"
     :text-transform :uppercase}]

   [:.garden-runtime-dot
    {:width (px 8)
     :height (px 8)
     :border-radius "999px"
     :background "var(--garden-accent)"
     :box-shadow "0 0 12px rgba(68, 214, 44, 0.55)"}]

   [:.uix-island
    {:min-height (px 220)
     :border (str (px 1) " dashed rgba(255, 255, 255, 0.12)")
     :background "rgba(255, 255, 255, 0.02)"}]

   [:.uix-bridge-panel
    {:display :flex
     :flex-direction :column
     :gap (px 16)
     :padding (px 20)
     :background "var(--garden-panel)"
     :color "#ffffff"
     :font-family "\"Inter\", system-ui, sans-serif"
     :min-height (px 220)}]

   [:.uix-bridge-header
    {:display :flex
     :justify-content :space-between
     :align-items :center
     :gap (px 16)}]

   [:.uix-bridge-title
    {:font-size (px 12)
     :font-family "\"JetBrains Mono\", monospace"
     :letter-spacing "0.24em"
     :text-transform :uppercase
     :color "#9ca3af"}]

   [:.uix-bridge-metric
    {:display :flex
     :flex-direction :column
     :gap (px 4)}]

   [:.uix-bridge-metric-label
    {:font-size (px 10)
     :font-family "\"JetBrains Mono\", monospace"
     :letter-spacing "0.18em"
     :text-transform :uppercase
     :color "#6b7280"}]

   [:.uix-bridge-metric-value
    {:font-size (px 24)
     :font-weight 800
     :letter-spacing "-0.04em"}]

   [:.uix-bridge-button
    {:display :inline-flex
     :align-items :center
     :justify-content :center
     :gap (px 8)
     :padding (str (px 10) " " (px 12))
     :border (str (px 1) " solid rgba(255,255,255,0.12)")
     :background "rgba(255,255,255,0.04)"
     :color "#ffffff"
     :font-family "\"JetBrains Mono\", monospace"
     :font-size (px 10)
     :text-transform :uppercase
     :letter-spacing "0.18em"
     :cursor :pointer}
    [:&:hover
     {:border-color "rgba(68, 214, 44, 0.45)"
      :background "rgba(68, 214, 44, 0.08)"}]]

   [:.uix-bridge-list
    {:display :grid
     :grid-template-columns "repeat(2, minmax(0, 1fr))"
     :gap (px 10)}]

   [:.uix-bridge-list-item
    {:padding (px 12)
     :border (str (px 1) " solid rgba(255,255,255,0.08)")
     :background "rgba(255,255,255,0.03)"}]

   [:.uix-bridge-list-key
    {:display :block
     :font-size (px 10)
     :font-family "\"JetBrains Mono\", monospace"
     :letter-spacing "0.16em"
     :text-transform :uppercase
     :color "#6b7280"
     :margin-bottom (px 6)}]

   [:.uix-bridge-list-value
    {:font-size (px 16)
     :font-weight 700}]

   (at-media {:max-width "768px"}
     [:.garden-stack-grid {:grid-template-columns "minmax(0, 1fr)"}]
     [:.uix-bridge-list {:grid-template-columns "minmax(0, 1fr)"}])])

(defn css-output []
  (garden/css {:pretty-print? true} styles))

(defn write-css! []
  (let [file (io/file output-path)]
    (io/make-parents file)
    (spit file (css-output))
    (.getAbsolutePath file)))

(defn -main [& _]
  (println "Wrote Garden CSS to" (write-css!)))
