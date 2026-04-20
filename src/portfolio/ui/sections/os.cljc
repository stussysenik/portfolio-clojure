(ns portfolio.ui.sections.os
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn OsSection []
  (e/client
    (let [facts (e/server (db/get-os-facts))
          summary (e/server (db/get-runtime-summary))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "OS")))

        (dom/div
          (dom/props {:class "space-y-6"})
          (dom/div
            (dom/props {:class "garden-card p-6"})
            (dom/div
              (dom/props {:class "flex flex-wrap items-center justify-between gap-4"})
              (dom/div
                (dom/div
                  (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-2"})
                  (dom/text "Runtime summary"))
                (dom/h3
                  (dom/props {:class "text-2xl font-black tracking-tight"})
                  (dom/text (:system/runtime summary)))
                (dom/p
                  (dom/props {:class "mt-2 text-sm text-gray-400"})
                  (dom/text (:system/status summary))))
              (dom/div
                (dom/props {:class "garden-runtime-chip"})
                (dom/span (dom/props {:class "garden-runtime-dot"}) (dom/text ""))
                (dom/text (str "Entities: " (:entity-count summary))))))

          (dom/div
            (dom/props {:class "grid gap-6 lg:grid-cols-[1.1fr_0.9fr]"})
            (dom/div
              (dom/props {:class "space-y-4"})
              (doseq [[label value] facts]
                (dom/div
                  (dom/props {:class "flex items-center justify-between py-3 border-b border-white/5"})
                  (dom/span
                    (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest"})
                    (dom/text label))
                  (dom/span
                    (dom/props {:class "text-sm text-white text-right"})
                    (dom/text value)))))
            (dom/div
              (dom/props {:class "garden-card uix-island p-6"})
              (dom/div
                (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-3"})
                (dom/text "UIx sidecar"))
              (dom/h3
                (dom/props {:class "text-xl font-black tracking-tight"})
                (dom/text "React-powered tooling surface"))
              (dom/p
                (dom/props {:class "mt-2 text-sm text-gray-400"})
                (dom/text "A UIx panel is mounted by the client boot path so the Electric shell and a React sidecar now live in the same runtime."))
              (dom/div
                (dom/props {:class "mt-4 garden-runtime-chip"})
                (dom/span (dom/props {:class "garden-runtime-dot"}) (dom/text ""))
                (dom/text "UIx sidecar mounted")))))))))
