# Specification: Three.js Integration

> **ID**: `07-threejs-integration`
> **Type**: Presentation
> **Status**: Draft
> **Author**: @me
> **Parent Spec**: `03-frontend-architecture`
> **Related Files**: `src/portfolio/threejs/scene.clj`

---

## 🎯 Summary

This specification defines the integration of **Three.js** for 3D rendering within the Electric Clojure environment, enabling a spatial, immersive interface for the portfolio.

---

## 🏗️ Architecture

The 3D scene is a client-side component managed by Electric. It bridges the gap between functional reactive programming and stateful imperative WebGL rendering.

### 1. Scene Management (`portfolio.threejs.scene`)

- **Containerization**: Use `e/ref` to capture a DOM element as the Three.js renderer target.
- **Reactive Lifecycle**: Use `e/Effect` to initialize and clean up the Three.js scene, camera, and renderer.
- **Animation Loop**: A standard `requestAnimationFrame` loop is started upon component mount.

### 2. Camera and Navigation

- **Perspective**: Standard `PerspectiveCamera` with reactive updates on window resize.
- **Spatial Navigation**: Camera position and rotation can be bound to Electric atoms, allowing for cross-client synchronized navigation or programmatic movement (e.g., "fly-to" features).

---

## 🔧 Technical Components

### Integration Pattern

```clojure
(e/client
  (let [container (e/ref nil)]
    (e/Effect
      (fn []
        (when-let [el @container]
          (let [scene (js/THREE.Scene.)
                renderer (js/THREE.WebGLRenderer.)]
            (.appendChild el (.-domElement renderer))
            ;; Animation and Cleanup
            #(.removeChild el (.-domElement renderer))))))))
```

### Rendering Data from XTDB

Spatial entities in XTDB (like notes with `x, y, z` coordinates) are queried on the server and rendered as 3D objects on the client.

---

## 📋 Integration Patterns

### 1. Reactive Object Synchronization
Objects in the scene can have their properties (position, scale, visibility) bound to Electric reactive state. Changes in the database automatically trigger object updates in the 3D scene.

### 2. Interaction (Raycasting)
Interaction with 3D objects is handled via Three.js Raycaster, which maps 2D mouse coordinates to 3D hits, enabling selection and inspection of spatial data.

---

## ✅ Motivation

**Problem**: Traditional 2D web layouts limit the expressive potential of a "Designer's OS".

**Solution**: By embedding a full 3D engine, we can create spatial layouts, semantic zoom interfaces, and interactive data visualizations that go beyond the limitations of the DOM.

---

## 🧪 Validation

- **Render Quality**: Verify scene renders correctly with lighting and materials.
- **Resize Handling**: Ensure the renderer scales properly without distortion.
- **Frame Rate**: Maintain 60 FPS for smooth interactions.

---

## 📅 Timeline

- [x] Basic Three.js scene scaffold
- [x] Window resize handling
- [ ] Integration with XTDB spatial notes
- [ ] Shader-based post-processing effects
