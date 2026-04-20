(ns portfolio.stores.toast
  "Toast notification store — success, error, info alerts.
   Electric atoms replacing Svelte stores."
  (:require [electric.compiler :as e]))

(set! *electric* true)

#?(:cljs (defonce !toasts (e/atom [])))
#?(:cljs (defonce !next-id (e/atom 0)))

(defn dismiss [id]
  (e/client
    (swap! !toasts (fn [ts] (vec (remove #(= (:id %) id) ts))))))

(defn add [msg type]
  (e/client
    (let [id (swap! !next-id inc)
          new-toast {:id id :message msg :type (or type "info")}]
      (swap! !toasts conj new-toast)
      ;; Auto-dismiss after 3 seconds
      (e/Effect
        (fn []
          (let [timer (js/setTimeout (fn [] (dismiss id)) 3000)]
            (fn [] (js/clearTimeout timer))))))))

(defn success [msg] (add msg "success"))
(defn error [msg] (add msg "error"))
(defn info [msg] (add msg "info"))

(defn active-toasts []
  (e/client
    (e/watch !toasts)))
