(ns portfolio.ui.sections.works
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(defn format-work-date [{:keys [year month]}]
  (if month
    (str year "." (if (< month 10) "0" "") month)
    (str year)))

(defn availability-label [{:keys [embed-mode preview-url canonical-url]}]
  (cond
    (= embed-mode :inline) "embedded"
    preview-url "preview"
    canonical-url "external"
    :else "listed"))

(defn external-first-count [works]
  (count (remove #(or (:embed-available? %)
                      (:preview-url %))
                 works)))

(e/defn ColorfulWorksTable [works title max-count]
  (let [display-works (vec (if max-count
                             (take max-count works)
                             works))]
    (dom/section
      (dom/props {:class "w-full"})
      (dom/div
        (dom/props {:class "mb-5 flex items-center gap-3 border-b border-black/10 pb-3"})
        (dom/span
          (dom/props {:class "text-[12px] text-[#8a8a8a]"})
          (dom/text "◆"))
        (dom/h2
          (dom/props {:class "m-0 text-[0.8rem] font-bold uppercase tracking-[0.08em]"})
          (dom/text title))
        (dom/span
          (dom/props {:class "font-mono text-[11px] uppercase tracking-[0.18em] text-[#8a8a8a]"})
          (dom/text (str "[" (count display-works) "]"))))
      (dom/div
        (dom/props {:class "grid gap-2"})
        (doseq [work display-works]
          (dom/div
            (dom/props {:class "rounded-[18px] border border-black/10 px-4 py-3"})
            (dom/p
              (dom/props {:class "m-0 font-mono text-[12px] text-[#222222]/75"})
              (dom/text (str (format-work-date work) " · " (:title work))))))))))

(e/defn WorksSection []
  (e/client
    (let [works (e/server (db/get-works))
          total-count (count works)
          embed-count (count (filter :embed-available? works))
          preview-count (count (filter :preview-url works))
          external-count (external-first-count works)]
      (dom/section
        (dom/props {:class "w-full"})
        (dom/div
          (dom/props {:class "border-b border-black/10 pb-8"})
          (dom/div
            (dom/props {:class "flex items-center gap-3"})
            (dom/span
              (dom/props {:class "text-[12px] text-[#8a8a8a]"})
              (dom/text "◆"))
            (dom/p
              (dom/props {:class "m-0 font-mono text-[12px] uppercase tracking-[0.24em] text-[#8a8a8a]"})
              (dom/text "works")))
          (dom/h1
            (dom/props {:class "mt-5 max-w-[9ch] text-[clamp(4rem,11vw,7rem)] font-black leading-[0.9] tracking-[-0.08em]"})
            (dom/text "Live surfaces, colored entries, and small internet objects."))
          (dom/p
            (dom/props {:class "m-0 mt-5 max-w-[56rem] text-[1.05rem] leading-9 text-[#404040]"})
            (dom/text "This page stays closer to the old site logic: first an index you can scan, then the actual surfaces. Not a product grid, not a startup deck.")))
        (dom/div
          (dom/props {:class "mt-8 grid gap-8 lg:grid-cols-[minmax(0,1.15fr)_19rem] lg:gap-10"})
          (dom/div
            (dom/props {:class "grid gap-4 text-[1rem] leading-8 text-[#404040]"})
            (dom/p
              (dom/props {:class "m-0"})
              (dom/text "Projects here are intentionally varied: tools, AR experiments, writing constraints, interface studies, and coded artifacts that only make sense once they are running."))
            (dom/p
              (dom/props {:class "m-0"})
              (dom/text "The route parity target is stable now, so this surface restores the quick-scan color index first. Live embeds can come back in a second pass without making the shell fragile again.")))
          (dom/aside
            (dom/props {:class "grid gap-3 border border-black/10 bg-white/45 px-5 py-5 text-[0.95rem] leading-7 text-[#404040]"})
            (dom/p
              (dom/props {:class "m-0 font-mono text-[11px] uppercase tracking-[0.24em] text-[#8a8a8a]"})
              (dom/text "Notes"))
            (dom/p
              (dom/props {:class "m-0"})
              (dom/text (str total-count " public entries surfaced right now.")))
            (dom/p
              (dom/props {:class "m-0"})
              (dom/text (str embed-count " support inline embed, "
                             preview-count " expose preview deploys, and "
                             external-count " stay external-first.")))
            (dom/p
              (dom/props {:class "m-0"})
              (dom/text "Color rows bring back the old quick-scan behavior while the action set stays explicit: canonical, preview, or embed when present."))))
        (dom/div
          (dom/props {:class "mt-8 grid gap-2"})
          (doseq [work works]
            (dom/div
              (dom/props {:class "rounded-[18px] border border-black/10 px-4 py-3"})
              (dom/p
                (dom/props {:class "m-0 font-mono text-[12px] text-[#222222]/75"})
                (dom/text (str (format-work-date work)
                               " · "
                               (:title work)
                               " · "
                               (availability-label work)))))))))))
