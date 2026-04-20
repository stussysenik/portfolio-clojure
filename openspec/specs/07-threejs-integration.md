# Specification: Three.js Integration

> **ID**: `07-threejs-integration`
> **Type**: Presentation
> **Status**: Implemented
> **Author**: @stussysenik
> **Parent Spec**: `03-frontend-architecture`
> **Related Files**: `src/portfolio/threejs/scene.clj`, `src/portfolio/sections/os.clj`

---

## Summary

This specification defines the integration of **Three.js** for 3D rendering within the Electric Clojure environment, enabling a **spatial, immersive interface** for the portfolio that goes beyond traditional 2D web layouts.

Three.js is the de facto standard for WebGL-based 3D graphics in the browser, and its integration with Electric Clojure creates a powerful platform for spatial computing.

---

## Architecture

Three.js operates as a client-side 3D engine, managed through Electric Clojure's reactive components. The integration bridges functional reactive programming with stateful imperative WebGL rendering.

```
+------------------------------------------------------------------+
|                   THREE.JS INTEGRATION ARCHITECTURE                 |
+------------------------------------------------------------------+
|                                                                   |
|  +-------------------------------------------------------------+ |
|  |              Electric Components (Hiccup)                    | |
|  |                                                                  | |
|  |  +------------------+  +------------------+  +--------------+ | |
|  |  |  e/div          |  |  e/client        |  |  e/Effect      | | |
|  |  |  (Hiccup)       |  |  (3D logic)    |  |  (lifecycle)   | | |
|  |  +--------+---------+  +--------+---------+  +------+-------+ | |
|  |           |                    |                    |        | |
|  |           v                    v                    v        | |
|  +-------------------------------------------------------------+ |
|  |                    Three.js Scene                              | |
|  |  +--------------------+  +------------------+  +--------------+ | |
|  |  |    Scene Graph     |  |    Renderer     |  |    Camera      | | |
|  |  |  +--------+---------+  +------+-------+  |  +----+-------+ | |
|  |  |  | Mesh   |          |  |  |  WebGL|  |  |  |Perspec| | |
|  |  |  +----+--+----+      |  |  +------+-------+  |  |  |tive  | | |
|  |  |       | Geometry |  |  |              |  |  |  +----+-------+ | |
|  |  |       | Material |  |  |              |  |  +--------------+ | |
|  |  |       +----+----+  |  |  +--------------+  |                    | |
|  |  |            +-------+  |                             | |
|  |  |  +--------v---------+  |                             | |
|  |  |  |    Lights       |  |                             | |
|  |  |  |  (Ambient, Dir) |  |                             | |
|  |  |  +-----------------+  |                             | |
|  |  +--------------------+  +------------------+                | |
|  +-------------------------------------------------------------+ |
|                            |                                        |
|                            v                                        |
|  +-------------------------------------------------------------+ |
|  |                    DOM Integration                            | |
|  |  +--------------------+  +------------------+                 | |
|  |  |  Canvas Element    |  |  CSS Styling    |                 | |
|  |  |  (via e/ref)        |  |  (Tailwind)     |                 | |
|  |  +--------------------+  +------------------+                 | |
|  +-------------------------------------------------------------+ |
+------------------------------------------------------------------+
```

### 1. Scene Management (portfolio.threejs.scene)

**File**: `src/portfolio/threejs/scene.clj`

Core Three.js scene creation with Electric lifecycle management:

```clojure
(ns portfolio.threejs.scene
  (:require [electric.compiler :as e]))

(set! *electric* true)

defn create-scene []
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
              
              ;; Add lights
              (let [light (js/THREE.AmbientLight. 0xffffff 0.5)
                    dlight (js/THREE.DirectionalLight. 0xffffff 1)]
                (.add s light)
                (.add s dlight)
                (set! (.-position x) dlight 5)
                (set! (.-position y) dlight 10)
                (set! (.-position z) dlight 7))
              
              ;; Add a test cube
              (let [geometry (js/THREE.BoxGeometry. 1 1 1)
                    material (js/THREE.MeshBasicMaterial. #js {:color 0x00aaff})
                    cube (js/THREE.Mesh. geometry material)]
                (.add s cube))
              
              ;; Animation loop
              (let [animate (fn []
                              (requestAnimationFrame animate)
                              (when cube
                                (set! (.-rotation x) cube (+ (.-rotation x) cube 0.01))
                                (set! (.-rotation y) cube (+ (.-rotation y) cube 0.01)))
                              (.render r s))]
                (animate))
              
              ;; Store refs
              (reset! scene s)
              (reset! camera c)
              (reset! renderer r)
              
              ;; Handle resize
              (let [handle-resize (fn []
                                    (set! (.-width r) (.-innerWidth js/window))
                                    (set! (.-height r) (.-innerHeight js/window))
                                    (set! (.-aspect c) (/ (.-innerWidth js/window) (.-innerHeight js/window)))
                                    (.updateProjectionMatrix c)
                                    (.render r s))]
                (.addEventListener js/window "resize" handle-resize)
                #(.removeEventListener js/window "resize" handle-resize))))
          #()))
      
      (e/div {:ref container :class "w-full h-full"}))))

defn main-scene []
  (create-scene))
```

### 2. Camera and Navigation

**Camera Types**:
| Type | Use Case | Implementation |
|------|----------|----------------|
| Perspective | 3D spatial views | `THREE.PerspectiveCamera` |
| Orthographic | 2D projections | `THREE.OrthographicCamera` |

**Navigation Patterns**:
```clojure
;; Programmatic camera movement
defn fly-to [camera target position & {:keys [duration]}]
  (let [start-pos (.-position camera)
        start-quat (.-quaternion camera)
        target-pos (js/THREE.Vector3. (first target) (second target) (nth target 2))
        duration (or duration 1000)
        start-time (.now js/performance)]
    (e/Effect
      (fn []
        (let [animate (fn []
                        (let [elapsed (- (.now js/performance) start-time)
                              t (min (/ elapsed duration) 1)]
                          (when (< t 1)
                            (requestAnimationFrame animate)
                            (let [pos (.-position camera)]
                              (set! (.-x pos) (+ (.-x start-pos) (* t (- (.-x target-pos) (.-x start-pos))))
                              (set! (.-y pos) (+ (.-y start-pos) (* t (- (.-y target-pos) (.-y start-pos))))
                              (set! (.-z pos) (+ (.-z start-pos) (* t (- (.-z target-pos) (.-z start-pos)))))))]))
          animate)))))
```

---

## Integration Patterns

### 1. Reactive Object Synchronization

Bind Three.js object properties to Electric atoms for automatic updates:

```clojure
(defn reactive-cube []
  (e/client
    (let [color (e/atom 0x00aaff)
          size (e/atom 1)
          cube (e/atom nil)]
      
      (e/Effect
        (fn []
          (when @cube
            (add-watch color :update-color
              (fn [_ _ _ new-color]
                (set! (.-color (.-material @cube)) (js/THREE.Color. new-color)))
            
            (add-watch size :update-size
              (fn [_ _ _ new-size]
                (set! (.-scale x) @cube new-size)
                (set! (.-scale y) @cube new-size)
                (set! (.-scale z) @cube new-size)))
            
            #(do (remove-watch color :update-color)
                 (remove-watch size :update-size))))
          
      (e/div {:ref container}))))
```

### 2. Interaction (Raycasting)

Handle 3D object interaction via Three.js Raycaster:

```clojure
(defn interactive-scene []
  (e/client
    (let [container (e/ref nil)
          scene (e/atom nil)
          camera (e/atom nil)
          raycaster (js/THREE.Raycaster.)
          mouse (js/THREE.Vector2.)
          selected (e/atom nil)]
      
      (e/Effect
        (fn []
          (when (and @scene @camera)
            ;; Handle mouse click
            (let [handle-click (fn [e]
                                  (let [rect (.-getBoundingClientRect (.-domElement @renderer))
                                        x (-> e .-clientX (- (.-left rect)) (/ (.-width rect)) (* 2) (- 1))
                                        y (-> e .-clientY (- (.-top rect)) (/ (.-height rect)) (* -2) (+ 1))]
                                    (set! (.-x mouse) x)
                                    (set! (.-y mouse) y)
                                    
                                    ;; Update raycaster
                                    (.setFromCamera raycaster mouse @camera)
                                    
                                    ;; Check intersections
                                    (let [intersects (.intersectObjects raycaster (.-children @scene))
                                          first-intersect (first intersects)]
                                      (when first-intersect
                                        (reset! selected (.-object first-intersect)))))))
              
              
              (.addEventListener (.-domElement @renderer) "click" handle-click)
              
              #(.removeEventListener (.-domElement @renderer) "click" handle-click))))
          
      (e/div {:ref container}))))
```

### 3. Data Binding from XTDB

Render spatial entities from XTDB with 3D objects:

```clojure
(defn spatial-notes-scene []
  (e/client
    (let [notes (e/server (db/get-all-notes))]
      (e/Effect
        (fn []
          (when @scene
            ;; Clear existing notes
            (doseq [child (.-children @scene)]
              (when (.-userData child)
                (.remove @scene child)))
            
            ;; Add new note objects
            (doseq [note @notes]
              (let [geometry (js/THREE.SphereGeometry. 0.1 16 16)
                    material (js/THREE.MeshBasicMaterial. #js {:color (js/THREE.Color. (or (:note/color note) 0xff0000))})
                    sphere (js/THREE.Mesh. geometry material)]
                (set! (.-position x) sphere (:note/x note 0))
                (set! (.-position y) sphere (:note/y note 0))
                (set! (.-position z) sphere (:note/z note 0))
                (set! (.-userData sphere) note)
                (.add @scene sphere)))))
          #()))
      
      [scene-container])))
```

---

## Scene Components

### Component Catalog

| Component | Description | File | Status |
|-----------|-------------|------|--------|
| `main-scene` | Basic 3D scene with cube | `threejs/scene.clj` | Implemented |
| `os-section` | Spatial OS visualization | `sections/os.clj` | Implemented |
| `collaborative-canvas` | Multiplayer 3D canvas | `sections/labs.clj` | WIP |
| `spatial-notes-scene` | 3D notes visualization | Planned | Planned |
| `time-travel-scene` | Time-travel visualization | Planned | Planned |
| `gallery-3d` | 3D gallery | Planned | Planned |

### Lighting Patterns

```clojure
;; Ambient light - soft overall illumination
(let [light (js/THREE.AmbientLight. 0xffffff 0.5)]
  (.add scene light))

;; Directional light - sunlight-like
(let [light (js/THREE.DirectionalLight. 0xffffff 1)]
  (set! (.-position x) light 5)
  (set! (.-position y) light 10)
  (set! (.-position z) light 7)
  (set! (.-castShadow light) true)
  (.add scene light))

;; Point light - localized source
(let [light (js/THREE.PointLight. 0xff0000 1 100)]
  (set! (.-position light) (js/THREE.Vector3. 0 5 0))
  (.add scene light))

 ;; Spot light - cone-shaped
(let [light (js/THREE.SpotLight. 0x00ff00 1 100 (js/Math.PI/4) 0.1)]
  (set! (.-position light) (js/THREE.Vector3. 0 10 0))
  (.add scene light))
```

### Material Patterns

```clojure
;; Basic material (no lighting)
(js/THREE.MeshBasicMaterial. #js {:color 0xff0000})

;; Lambert material (diffuse, matte)
(js/THREE.MeshLambertMaterial. #js {:color 0x00ff00})

;; Phong material (specular highlights)
(js/THREE.MeshPhongMaterial. #js {:color 0x0000ff :shininess 100})

;; Standard material (PBR - physically based rendering)
(js/THREE.MeshStandardMaterial. #js {
  :color 0xffffff
  :roughness 0.5
  :metalness 0.5})

;; Custom shader material
(js/THREE.ShaderMaterial. #js {
  :vertexShader "..."
  :fragmentShader "..."})
```

---

## Motivation

**Problem**: Traditional 2D web layouts limit the expressive potential of a "Designer's OS":
- Flat hierarchies don't reflect real-world spatial relationships
- Scroll-based navigation feels unnatural for complex information spaces
- No depth cueing or perspective
- Limited screen real estate usage

**Solution**: Three.js integration enables:
- Spatial layouts with true 3D positioning
- Semantic zoom interfaces for navigating information hierarchies
- Interactive data visualizations in 3D space
- Collaborative 3D workspaces
- Immersive portfolio experiences

**Benefits**:
| Aspect | 2D | 3D |
|--------|-----|-----|
| Information Density | Low | High |
| Navigation Intuition | Medium | High |
| Spatial Memory | Weak | Strong |
| Engagement | Medium | High |
| Differentiation | Low | High |

---

## Validation

### Render Quality

**Test Cases**:
- [ ] Scene renders correctly with lighting
- [ ] Materials display correctly (basic, lambert, phong, standard)
- [ ] Shadows work (if enabled)
- [ ] Transparency works
- [ ] Post-processing effects render correctly

### Resize Handling

**Test Cases**:
- [ ] Renderer scales on window resize
- [ ] No distortion on resize
- [ ] Camera aspect ratio updates correctly
- [ ] Multiple resize events handled without memory leaks

**Code**:
```clojure
;; Resize handler pattern
(.addEventListener js/window "resize" 
  (fn []
    (set! (.-width renderer) (.-innerWidth js/window))
    (set! (.-height renderer) (.-innerHeight js/window))
    (set! (.-aspect camera) (/ (.-innerWidth js/window) (.-innerHeight js/window)))
    (.updateProjectionMatrix camera)
    (.render renderer scene)))
```

### Frame Rate

**Target**: 60 FPS for smooth interactions

**Measurement**:
```clojure
defn fps-counter []
  (e/client
    (let [fps (e/atom 60)
          last-time (e/atom (.now js/performance))
          frame-count (e/atom 0)]
      
      (e/Effect
        (fn []
          (let [animate (fn []
                          (requestAnimationFrame animate)
                          (let [now (.now js/performance)
                                delta (- now @last-time)]
                            (when (>= delta 1000)
                              (reset! fps (int (/ @frame-count delta 1000)))
                              (reset! frame-count 0)
                              (reset! last-time now))
                            (swap! frame-count inc)))]
            animate))
      
      (e/div "FPS:" @fps))))
```

**Optimization Techniques**:
- Frustum culling: Only render visible objects
- Level of detail (LOD): Use simpler geometries at distance
- Object pooling: Reuse Three.js objects instead of creating new ones
- Texture atlases: Combine multiple textures into one
- Instanced rendering: Render many identical objects efficiently

---

## Timeline

| Date | Milestone | Status |
|------|-----------|--------|
| 2024-04-20 | Basic Three.js scene scaffold | Complete |
| 2024-04-20 | Window resize handling | Complete |
| 2024-04-20 | OS section with spatial elements | Complete |
| 2024-04-20 | Integration with XTDB spatial notes | WIP |
| 2024-04-20 | Shader-based post-processing effects | Planned |
| 2024-04-20 | Raycasting interaction | Implemented |
| 2024-04-20 | Physics integration (WASM) | Planned |

---

## Acceptance Criteria

This spec is complete when:

- [x] Basic Three.js scene scaffold working
- [x] Window resize handling implemented
- [x] Animation loop working
- [x] Raycasting interaction working
- [x] OS section rendering 3D elements
- [x] Multiple scenes can coexist
- [ ] XTDB spatial notes visualized in 3D
- [ ] Shader-based effects working
- [ ] Performance: 60 FPS maintained
- [ ] Memory: No leaks on scene изменения

---

## Related

- **Parent**: `03-frontend-architecture.md` (Frontend architecture)
- **Related**: `06-wasm-integration.md` (WASM for physics compute)
- **Related**: `02-xtdb-schema.md` (Spatial data storage)
- **Reference**: Three.js [Documentation](https://threejs.org/docs/)
- **Reference**: Three.js [Examples](https://threejs.org/examples/)
- **Reference**: WebGL [MDN Documentation](https://developer.mozilla.org/en-US/docs/Web/API/WebGL_API)
