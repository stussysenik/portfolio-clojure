(ns portfolio.ui.sections.ascii
  (:require [hyperfiddle.electric3 :as e]
            [hyperfiddle.electric-dom3 :as dom]
            [portfolio.db.queries :as db]))

(e/defn AsciiSection []
  (e/client
    (let [topology-art (e/server (db/get-topology-art))]
      (dom/div
        (dom/props {:class "p-8 md:p-16 max-w-5xl mx-auto"})
        (dom/div
          (dom/props {:class "flex items-baseline justify-between mb-12 border-b border-white/10 pb-4"})
          (dom/h2
            (dom/props {:class "text-3xl font-black uppercase tracking-tighter"})
            (dom/text "Topology")))
        (dom/div
          (dom/props {:class "grid grid-cols-1 lg:grid-cols-3 gap-8"})
          (dom/div
            (dom/props {:class "lg:col-span-2"})
            (dom/pre
              (dom/props {:class "font-mono text-xs text-green-500/70 bg-black p-6 border border-white/5 overflow-auto leading-[14px]"})
              (dom/text topology-art)))
          (dom/div
            (dom/props {:class "space-y-6"})
            (dom/div
              (dom/h3
                (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-3"})
                (dom/text "Architecture"))
              (dom/p
                (dom/props {:class "text-sm text-gray-400"})
                (dom/text "Electric Clojure erases the network boundary. Server and client compose as one continuous program.")))
            (dom/div
              (dom/h3
                (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-3"})
                (dom/text "Bitemporal"))
              (dom/p
                (dom/props {:class "text-sm text-gray-400"})
                (dom/text "XTDB now backs the public shell, so query history and valid-time aware data are available from the live stack.")))
            (dom/div
              (dom/h3
                (dom/props {:class "text-xs font-mono text-gray-500 uppercase tracking-widest mb-3"})
                (dom/text "Malleability"))
              (dom/p
                (dom/props {:class "text-sm text-gray-400"})
                (dom/text "Smalltalk philosophy: every element is inspectable and editable. The system is the tool.")))))))))
