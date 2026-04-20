(ns portfolio.ui.uix-runtime
  (:require [uix.core :as uix :refer [$ defui]]
            [uix.dom :as uix.dom]))

(defui RuntimePanel [{:keys [runtime entity-count kinds]}]
  (let [[clicks set-clicks!] (uix/use-state 0)]
    ($ :div.uix-bridge-panel.garden-card
      ($ :div.uix-bridge-header
        ($ :div
          ($ :div.uix-bridge-title "UIx Bridge")
          ($ :div {:style {:font-size "14px" :font-weight 700}}
            runtime))
        ($ :div.garden-runtime-chip
          ($ :span.garden-runtime-dot)
          "React sidecar live"))
      ($ :div.garden-stack-grid
        ($ :div.uix-bridge-metric
          ($ :span.uix-bridge-metric-label "XTDB entities")
          ($ :span.uix-bridge-metric-value entity-count))
        ($ :div.uix-bridge-metric
          ($ :span.uix-bridge-metric-label "Local clicks")
          ($ :span.uix-bridge-metric-value clicks)))
      ($ :button.uix-bridge-button {:on-click #(set-clicks! inc)}
        "Ping UIx")
      ($ :div.uix-bridge-list
        (for [[k v] kinds]
          ($ :div.uix-bridge-list-item {:key (name k)}
            ($ :span.uix-bridge-list-key (name k))
            ($ :span.uix-bridge-list-value v)))))))

(defn mount! [el props]
  (let [root (uix.dom/create-root el)]
    (uix.dom/render-root ($ RuntimePanel props) root)
    #(uix.dom/unmount-root root)))
