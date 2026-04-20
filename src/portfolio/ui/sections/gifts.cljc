(ns portfolio.ui.sections.gifts
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn GiftsSection []
  (e/client
    (let [gifts (e/server (db/get-gifts))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-3xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Gifts")))
        (dom/div
          (dom/props {:class "space-y-8"})
          (dom/blockquote
            (dom/props {:class "text-xl font-light text-gray-300 italic leading-relaxed border-l-2 border-white/20 pl-6"})
            (dom/text (:body gifts)))
          (dom/div
            (dom/props {:class "bg-designer-gray p-6 border border-white/5 space-y-4"})
            (dom/h3
              (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest"})
              (dom/text "Manifesto"))
            (dom/ul
              (dom/props {:class "space-y-2 text-sm text-gray-400"})
              (doseq [item (:manifesto gifts)]
                (dom/li (dom/text item))))
            (dom/p
              (dom/props {:class "text-xs text-gray-600 font-mono mt-4"})
              (dom/text (str "If you'd like to send something physical: " (:contact gifts))))))))))
