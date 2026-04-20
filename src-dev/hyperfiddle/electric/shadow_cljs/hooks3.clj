(ns hyperfiddle.electric.shadow-cljs.hooks3
  "Compatibility shim for the Electric v3 Shadow hook.

  The local Electric checkout resolves this namespace from `electric-secret`,
  but that implementation eagerly requires `shadow.cljs.build` during hook
  loading and fails in this app's compile path. This shim keeps the hook
  contract minimal: mark the build state so `hyperfiddle.electric3/boot-client`
  sees the required hook as installed."
  (:refer-clojure :exclude [compile]))

(defn reload-clj
  "Shadow build hook for Electric dev builds.

  Records the hook symbol in build state so Electric's boot-client macro can
  confirm the dev build is wired for hot reload."
  {:shadow.build/stage :compile-prepare}
  [build-state]
  (update build-state
    :hyperfiddle.electric.shadow-cljs/hooks3
    (fnil conj #{})
    'hyperfiddle.electric.shadow-cljs.hooks3/reload-clj))
