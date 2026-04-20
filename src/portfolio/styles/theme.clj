(ns portfolio.styles.theme
  (:require [garden.def :refer [defstyles]]
            [garden.stylesheet :refer [at-media]]
            [garden.units :refer [px em rem percent]]))

;; Tailwind-like utility classes as Garden defs
(deftheme base
  [:#_* {:box-sizing :border-box}]
  [:body {:background-color "#0a0a0a"
          :color "#ffffff"
          :font-family "-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif"
          :margin 0
          :padding 0
          :min-height "100vh"}]
  
  [:.text-white {:color "#ffffff"}]
  [:.text-gray-400 {:color "#9ca3af"}]
  [:.text-blue-400 {:color "#60a5fa"}]
  
  [:.bg-gray-900 {:background-color "#111827"}]
  [:.bg-gray-800 {:background-color "#1f2937"}]
  [:.bg-blue-500 {:background-color "#3b82f6"}]
  
  [:.p-4 {:padding (px 16)}]
  [:.p-8 {:padding (px 32)}]
  [:.mt-4 {:margin-top (px 16)}]
  [:.mt-8 {:margin-top (px 32)}]
  [:.mb-4 {:margin-bottom (px 16)}]
  [:.mb-8 {:margin-bottom (px 32)}]
  
  [:.rounded {:border-radius (px 4)}]
  [:.rounded-lg {:border-radius (px 8)}]
  
  [:.grid {:display :grid}]
  [:.flex {:display :flex}]
  [:.items-center {:align-items :center}]
  [:.justify-center {:justify-content :center}]
  [:.space-x-4 > * + * {:margin-left (px 16)}]
  
  [:a {:color "#60a5fa" :text-decoration :none}
   [:&:hover {:color "#93c5fd"}]])