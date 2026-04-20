(ns portfolio.threejs.scene
  (:require [electric.compiler :as e]))

(set! *electric* true)

(defn create-scene []
  "Create Three.js scene component"
  (e/client
    (let [container (e/ref nil)
          scene (e/atom nil)
          camera (e/atom nil)
          renderer (e/atom nil)]
      
      (e/Effect
        (fn []
          (when-let [el @container]
            (let [s (js/THREE.Scene.)
                  c (js/THREE.PerspectiveCamera. 75 (/ (.-innerWidth js/window) (.-innerHeight js/window)) 0.1 1000)
                  r (js/THREE.WebGLRenderer. #js {:antialias true :alpha true})]
              
              ;; Setup
              (set! (.-background s) (js/THREE.Color. 0x0a0a0a))
              (set! (.-size r) #js {:width (.-innerWidth js/window) :height (.-innerHeight js/window)})
              (.appendChild el (.-domElement r))
              
              ;; Camera position
              (set! (.-position z) c 5)
              
              ;; Add light
              (let [light (js/THREE.AmbientLight. 0xffffff 0.5)
                    dlight (js/THREE.DirectionalLight. 0xffffff 1)]
                (.add s light)
                (.add s dlight)
                (set! (.-position x) dlight 5)
                (set! (.-position y) dlight 10)
                (set! (.-position z) dlight 7))
              
              ;; Add a cube
              (let [geometry (js/THREE.BoxGeometry. 1 1 1)
                    material (js/THREE.MeshBasicMaterial. #js {:color 0x00aaff})
                    cube (js/THREE.Mesh. geometry material)]
                (.add s cube))
              
              ;; Animation loop
              (let [animate (fn []
                              (requestAnimationFrame animate)
                              (when @cube
                                (set! (.-rotation x) @cube (+ (.-rotation x) @cube 0.01))
                                (set! (.-rotation y) @cube (+ (.-rotation y) @cube 0.01)))
                              (.render r scene))]
                (animate))
              
              ;; Store refs
              (reset! scene s)
              (reset! camera c)
              (reset! renderer r)
              
              ;; Handle resize
              (let [handle-resize (fn []
                                    (set! (.-width r) (.-innerWidth js/window))
                                    (set! (.-height r) (.-innerHeight js/window))
                                    (.updateMatrix (.-projection c))
                                    (.render r s))]
                (.addEventListener js/window "resize" handle-resize)
                #(.removeEventListener js/window "resize" handle-resize))))
          #())
        
      (e/div {:ref container :class "w-full h-full"}))))

(defn main-scene []
  "Main Three.js scene for portfolio"
  (create-scene))
