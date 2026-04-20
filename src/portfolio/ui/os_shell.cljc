(ns portfolio.ui.os-shell
  (:require [clojure.string :as str]
            [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]
            [portfolio.ui.font-switcher :as font]
            [portfolio.ui.sections.academia :as academia]
            [portfolio.ui.sections.blog :as blog]
            [portfolio.ui.sections.cv :as cv]
            [portfolio.ui.sections.gifts :as gifts]
            [portfolio.ui.sections.hero :as hero]
            [portfolio.ui.sections.likes :as likes]
            [portfolio.ui.sections.process :as process]
            [portfolio.ui.sections.talks :as talks]
            [portfolio.ui.sections.terminal :as terminal]
            [portfolio.ui.sections.works :as works]
            [portfolio.ui.theme-switcher :as theme]))

(def nav-links
  [[:academia "re:mix"]
   [:terminal "terminal"]
   [:process "process"]
   [:works "works"]
   [:talks "talks"]
   [:likes "likes"]
   [:blog "blog"]
   [:gifts "gifts"]
   [:cv "cv"]])

(def fallback-connections
  [{:label "GitHub" :href "https://github.com/stussysenik"}
   {:label "LinkedIn" :href "https://www.linkedin.com/in/mxzou"}
   {:label "Instagram" :href "https://instagram.com/mx.zou"}
   {:label "IMDB" :href "https://www.imdb.com/name/nm14502866/"}
   {:label "Email" :href "mailto:itsmxzou@gmail.com"}])

(defn read-location-route []
  #?(:cljs (let [hash (some-> js/window .-location .-hash (str/replace #"^#" ""))]
             (keyword (if (str/blank? hash) "home" hash)))
     :clj :home))

(defonce !current-page (atom (read-location-route)))

#?(:cljs
   (defonce _hash-listener
     (do
       (.addEventListener js/window "hashchange"
         (fn [_] (reset! !current-page (read-location-route))))
       true)))

(defn sync-document-ui-state! [theme-value font-value]
  #?(:cljs (let [root js/document.documentElement]
             (.setAttribute root "data-theme" theme-value)
             (.setAttribute root "data-font" font-value))
     :clj nil))

(defn nav-link-class [active?]
  (str "text-[15px] leading-none transition-colors "
       (if active?
         "text-[#111111] underline underline-offset-4 decoration-[1px]"
         "text-[#444444] hover:text-[#111111]")))

(e/defn HomeSurface []
  (e/client
    (let [works-data (e/server (db/get-works))
          preview-count (count (filter :preview-url works-data))
          embed-count (count (filter :embed-available? works-data))]
      (dom/div
        (dom/props {:class "grid gap-10"})
        (hero/HeroSection)
        (dom/section
          (dom/props {:class "w-full pt-2"})
          (dom/div
            (dom/props {:class "grid gap-6 lg:grid-cols-[minmax(0,1.08fr)_19rem] lg:gap-8"})
            (works/ColorfulWorksTable works-data "Selected Works" 6)
            (dom/aside
              (dom/props {:class "grid gap-4 border border-black/10 bg-white/45 px-5 py-5"})
              (dom/div
                (dom/props {:class "grid gap-1"})
                (dom/p
                  (dom/props {:class "m-0 font-mono text-[11px] uppercase tracking-[0.24em] text-[#8a8a8a]"})
                  (dom/text "Current frame"))
                (dom/h2
                  (dom/props {:class "m-0 text-[1.25rem] font-semibold tracking-[-0.04em]"})
                  (dom/text "Sparse shell, colored index, stable runtime.")))
              (dom/p
                (dom/props {:class "m-0 text-[0.98rem] leading-8 text-[#404040]"})
                (dom/text "This rebuild keeps the thin editorial shell from the stronger Vercel snapshots while moving the works index onto one Electric data path."))
              (dom/p
                (dom/props {:class "m-0 text-[0.98rem] leading-8 text-[#404040]"})
                (dom/text (str preview-count " entries currently expose preview deploys and "
                               embed-count " support inline embeds in the data model.")))
              (dom/div
                (dom/props {:class "flex flex-wrap gap-x-5 gap-y-3 pt-1"})
                (doseq [[href label] [["#works" "Open works"]
                                      ["#cv" "Open CV"]
                                      ["#process" "Open process"]]]
                  (dom/a
                    (dom/props {:href href})
                    (dom/props {:class "text-[14px] leading-none text-[#444444] underline underline-offset-4 transition-colors hover:text-[#111111]"})
                    (dom/text label)))))))))))

(e/defn WorksSurface []
  (works/WorksSection))

(e/defn OsShell []
  (e/client
    (let [page (e/watch !current-page)
          profile (e/server (db/get-profile))
          current-theme (e/watch theme/!current-theme)
          current-font (e/watch font/!current-font)
          connections (or (:connections profile) fallback-connections)]
      (sync-document-ui-state! current-theme current-font)

      (dom/link
        (dom/props {:rel "icon"})
        (dom/props {:href "/favicon.svg"})
        (dom/props {:type "image/svg+xml"}))

      (dom/div
        (dom/props {:class "min-h-screen bg-[#f6f3ed] text-[#111111] font-sans"})
        (dom/props {:data-page (name page)})
        (dom/props {:data-theme current-theme})
        (dom/props {:data-font current-font})
        (dom/div
          (dom/props {:class "mx-auto max-w-[1120px] px-6 py-6 md:px-8 md:py-7"})
          (dom/header
            (dom/props {:class "border-b border-black/10 pb-6"})
            (dom/a
              (dom/props {:href "#home"})
              (dom/props {:class "inline-block text-[clamp(3.3rem,8vw,4.6rem)] font-black leading-[0.9] tracking-[-0.09em] text-[#111111]"})
              (dom/text (:name profile)))
            (dom/p
              (dom/props {:class "m-0 mt-4 max-w-[48rem] text-[1.1rem] leading-10 text-[#404040]"})
              (dom/text (:masthead-copy profile)))
            (dom/div
              (dom/props {:class "mt-8 grid gap-8 md:grid-cols-[minmax(0,1fr)_28rem] md:gap-10"})
              (dom/div
                (dom/props {:class "grid gap-4"})
                (dom/p
                  (dom/props {:class "m-0 font-mono text-[11px] uppercase tracking-[0.24em] text-[#9a9a9a]"})
                  (dom/text "Navigation"))
                (dom/nav
                  (dom/props {:class "flex flex-wrap gap-x-5 gap-y-3"})
                  (doseq [[route label] nav-links]
                    (dom/a
                      (dom/props {:href (str "#" (name route))})
                      (dom/props {:class (nav-link-class (= page route))})
                      (dom/text label)))))
              (dom/div
                (dom/props {:class "grid gap-4"})
                (dom/p
                  (dom/props {:class "m-0 font-mono text-[11px] uppercase tracking-[0.24em] text-[#9a9a9a]"})
                  (dom/text "Connections"))
                (dom/div
                  (dom/props {:class "flex flex-wrap gap-x-5 gap-y-3"})
                  (doseq [{:keys [label href]} connections]
                    (dom/a
                      (dom/props {:href href})
                      (dom/props {:target "_blank"})
                      (dom/props {:rel "noreferrer"})
                      (dom/props {:class "text-[15px] leading-none text-[#444444] transition-colors hover:text-[#111111]"})
                      (dom/text label)))))))
          (dom/main
            (dom/props {:class "pt-8"})
            (case page
              :home (HomeSurface)
              :works (WorksSurface)
              :academia (academia/AcademiaSection)
              :terminal (terminal/TerminalSection)
              :process (process/ProcessSection)
              :talks (talks/TalksSection)
              :likes (likes/LikesSection)
              :blog (blog/BlogSection)
              :gifts (gifts/GiftsSection)
              :cv (cv/CvSection)
              (HomeSurface))))))))
