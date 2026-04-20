(ns portfolio.ui.sections.hero
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(def donut-ascii
  (str
    "       LOADING DONUT...\n\n"
    "            @@@@@@@\n"
    "        @@@@       @@@@\n"
    "      @@@             @@@\n"
    "     @@     .-\"\"\"-.     @@\n"
    "    @@    .'  .-.  '.    @@\n"
    "    @@   /   (   )   \\   @@\n"
    "     @@  |    '-'    |  @@\n"
    "      @@@ \\         / @@@\n"
    "        @@@@'.___.'@@@@\n"
    "            @@@@@@@\n\n"
    "       drag / rotate / orbit"))

(e/defn HeroSection []
  (e/client
    (let [hero (e/server (db/get-hero))
          profile (e/server (db/get-profile))]
      (dom/section
        (dom/props {:class "w-full border-b border-black/10 pb-8"})
        (dom/p
          (dom/props {:class "m-0 font-mono text-[12px] uppercase tracking-[0.24em] text-[#9a9a9a]"})
          (dom/text (or (:eyebrow hero) "~/portfolio available")))
        (dom/div
          (dom/props {:class "mt-8 grid gap-8 lg:grid-cols-[minmax(0,1fr)_24rem] lg:items-start lg:gap-12"})
          (dom/div
            (dom/props {:class "space-y-6"})
            (dom/h1
              (dom/props {:class "m-0 max-w-[8ch] text-[clamp(4.5rem,12vw,7.7rem)] font-black leading-[0.88] tracking-[-0.09em]"})
              (dom/text (:name profile)))
            (dom/p
              (dom/props {:class "m-0 max-w-[38rem] text-[1.1rem] leading-10 text-[#404040] md:text-[1.2rem]"})
              (dom/text (or (:tagline hero) (:short-bio profile))))
            (dom/dl
              (dom/props {:class "grid gap-5 sm:grid-cols-2 sm:gap-x-10"})
              (dom/div
                (dom/props {:class "grid gap-1"})
                (dom/dt
                  (dom/props {:class "font-mono text-[11px] uppercase tracking-[0.24em] text-[#9a9a9a]"})
                  (dom/text "Location"))
                (dom/dd
                  (dom/props {:class "m-0 text-[1.02rem] text-[#171717]"})
                  (dom/text (:location profile))))
              (dom/div
                (dom/props {:class "grid gap-1"})
                (dom/dt
                  (dom/props {:class "font-mono text-[11px] uppercase tracking-[0.24em] text-[#9a9a9a]"})
                  (dom/text "Status"))
                (dom/dd
                  (dom/props {:class "m-0 text-[1.02rem] text-[#171717]"})
                  (dom/text (or (:status hero) (:availability profile))))))
          (dom/aside
            (dom/props {:class "justify-self-start border border-black/10 bg-white/60 px-6 py-5 lg:justify-self-end"})
            (dom/pre
              (dom/props {:class "m-0 font-mono text-[13px] leading-6 text-[#444444]"})
              (dom/text donut-ascii)))))))))
