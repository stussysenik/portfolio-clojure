(ns portfolio.ui.command-palette
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]))

(def commands
  {"g h"  "#home"
   "g w"  "#works"
   "g t"  "#talks"
   "g c"  "#cv"
   "g b"  "#blog"
   "g l"  "#likes"
   "g p"  "#process"
   "g g"  "#gallery"
   "g e"  "#terminal"
   "g o"  "#os"
   "g a"  "#academia"
   "g f"  "#gifts"})

(defonce !visible (atom false))

(e/defn CommandPalette []
  (e/client
    (let [visible? (e/watch !visible)]
      (when visible?
        (dom/div
          (dom/props {:class "fixed inset-0 z-[9999] bg-black/80 backdrop-blur-md flex items-start justify-center pt-32"})
          (dom/props {:onclick (fn [evt] (when (= (.-target evt) (.-currentTarget evt)) (reset! !visible false)))})
          (dom/div
            (dom/props {:class "w-full max-w-xl bg-designer-gray border border-white/10 p-6 font-mono"})
            (dom/h2
              (dom/props {:class "text-xs text-gray-500 uppercase tracking-widest mb-4"})
              (dom/text "Command Palette"))
            (dom/div
              (dom/props {:class "space-y-1"})
              (doseq [[key url] commands]
                  (dom/a
                    (dom/props {:href url})
                    (dom/props {:class "flex justify-between items-center px-3 py-2 hover:bg-white/5 transition-colors text-xs"})
                    (dom/span (dom/text (str key)))
                    (dom/span (dom/props {:class "text-gray-600"}) (dom/text (subs url 1))))))))))))
