(ns portfolio.electric.app
  {:electric true}
  (:require
   [electric.compiler :as e]
   [portfolio.db.queries :as db]
   [portfolio.sections.registry :as registry]
   [portfolio.sections.hero :as hero]
   [portfolio.sections.works :as works]
   [portfolio.sections.cv :as cv]
   [portfolio.sections.terminal :as terminal]
   [portfolio.sections.process :as process]
   [portfolio.sections.os :as os]
   [portfolio.sections.labs :as labs]
   [portfolio.sections.ascii :as ascii]
   [portfolio.electric.components :as comps]
   [clojure.string :as str]))

(set! *electric* true)

(defn nav-item [label route current-page]
  (e/client
    (let [active? (= current-page (keyword (str/replace route #"^/" "")))]
      (e/a {:href (str "#" (str/replace route #"^/" ""))
            :class (str "px-3 py-1 text-xs font-mono uppercase tracking-widest transition-colors "
                        (if active? "text-white border-b border-white" "text-gray-500 hover:text-white"))}
        label))))

(defn os-shell [page-content current-page]
  (e/client
    (e/div {:class "min-h-screen flex flex-col"}
      ;; Top Bar
      (e/header {:class "fixed top-0 w-full z-40 bg-black/80 backdrop-blur-md border-b border-white/5 flex items-center justify-between px-6 py-3"}
        (e/div {:class "flex items-center gap-8"}
          (e/a {:href "#home" :class "font-black tracking-tighter text-xl"} "D_OS")
          (e/nav {:class "hidden lg:flex items-center gap-4"}
            (nav-item. "Home" "/" current-page)
            (nav-item. "Works" "/works" current-page)
            (nav-item. "Terminal" "/terminal" current-page)
            (nav-item. "Process" "/process" current-page)
            (nav-item. "OS" "/os" current-page)
            (nav-item. "Lab" "/lab" current-page)
            (nav-item. "Topology" "/topology" current-page)
            (nav-item. "Inspector" "/inspector" current-page)))
        
        (e/div {:class "flex items-center gap-4 font-mono text-[10px] text-gray-500"}
          (e/span "SYSTEM_OK")
          (e/span (str "V" (or (:system/version (e/server (db/get-system-config))) "2.0.0")))))
      
      ;; Main Content
      (e/main {:class "flex-grow pt-16"}
        page-content)
      
      ;; Footer / Status Bar
      (e/footer {:class "bg-designer-gray border-t border-white/5 px-6 py-2 flex items-center justify-between text-[10px] font-mono text-gray-600"}
        (e/div "© 2024 STUSSYSENIK")
        (e/div {:class "flex gap-4"}
          (e/span "BITEMPORAL: ENABLED")
          (e/span "ELECTRIC: V3")))
      
      ;; Global Overlays
      [comps/inspector]]))

(defn inspector-view []
  (e/client
    (e/div {:class "p-8 max-w-4xl mx-auto"}
      (e/h2 {:class "text-3xl font-black uppercase mb-8"} "System Inspector")
      (e/div {:class "grid grid-cols-1 md:grid-cols-2 gap-8"}
        (e/div {:class "space-y-8"}
          (e/section
            (e/h3 {:class "text-xs font-mono text-gray-500 uppercase mb-4"} "Database Status")
            (e/div {:class "bg-designer-gray p-4 border border-white/10"}
              (e/server
                (let [items (db/get-portfolio-items)]
                  (e/div {:class "space-y-2"}
                    (e/p (str "Total Items: " (count items)))
                    (e/pre {:class "text-[10px] text-gray-400 overflow-auto max-h-40"} (pr-str items)))))))
          
          (e/section
            (e/h3 {:class "text-xs font-mono text-gray-500 uppercase mb-4"} "Scratchpad")
            [comps/scratchpad]))
        
        (e/div
          (e/section
            (e/h3 {:class "text-xs font-mono text-gray-500 uppercase mb-4"} "Time Travel")
            (e/div {:class "bg-designer-gray p-4 border border-white/10"}
              [comps/time-slider])))))))

(defn app []
  (e/client
    (let [page (e/atom :home)]
      
      (e/Effect
        (fn []
          (let [handle-nav (fn []
                             (let [hash (-> js/window .-location .-hash (str/replace #"^#" ""))]
                               (reset! page (keyword (if (str/blank? hash) "home" hash)))))]
            (.addEventListener js/window "hashchange" handle-nav)
            (handle-nav)
            #(.removeEventListener js/window "hashchange" handle-nav))))
        
      [os-shell
       (case @page
         :home [hero/hero-section]
         :works [works/works-section]
         :cv [cv/cv-section]
         :terminal (e/div {:class "p-8 md:p-16 max-w-5xl mx-auto"} [terminal/terminal-section])
         :process [process/process-section]
         :os [os/os-section]
         :lab [labs/labs-section]
         :topology [ascii/ascii-section]
         :inspector [inspector-view]
         [hero/hero-section])
       @page])))
