# Frontend Architecture Specification

> **ID**: `03-frontend-architecture`
> **Type**: Subspec
> **Parent**: `00-projectile`
> **Status**: Active
> **Version**: 1.0.0
> **Created**: 2024-04-20
> **Owners**: @stussysenik

---

## 🎯 Summary

The frontend architecture uses **Electric Clojure's Hiccup** for declarative UI rendering, combined with **Three.js** for 3D graphics and **Garden** for programmatic CSS. The architecture follows a **component-based** approach with **cross-boundary state management** via Electric atoms.

---

## 🏗️ Component Hierarchy

```
┌─────────────────────────────────────────────────────────────────┐
│                      FRONTEND ARCHITECTURE                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                          ROOT                                    │ │
│  │                    (portfolio.electric.app)                     │ │
│  │  ┌─────────────────────────────────────────────────────────┐ │ │
│  │  │                      ROUTER                                │ │ │
│  │  │  Hash-based: /, /lab, /blog, /inspector, /cv, /works    │ │ │
│  │  └──────────────────────────┬──────────────────────────────┘ │ │
│  │                                  │                              │ │
│  │         ┌────────────────────────┼────────────────────────┐  │ │
│  │         │                        │                        │  │ │
│  │         ▼                        ▼                        ▼  │ │
│  │  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │ │
│  │  │   HomePage      │  │    LabPage      │  │ InspectorPage   │  │ │
│  │  │                 │  │                 │  │                 │  │ │
│  │  │  ┌─────────────┐ │  │  ┌─────────────┐ │  │  ┌─────────────┐ │ │ │
│  │  │  │   Header    │ │  │  │   Header    │ │  │  │   Header    │ │ │ │
│  │  │  │   Nav       │ │  │  │   Nav       │ │  │  │   Nav       │ │ │ │
│  │  │  └──────┬──────┘ │  │  │  └──────┬──────┘ │  │  │  └──────┬──────┘ │ │ │
│  │  │         │           │  │         │           │  │         │           │ │ │
│  │  │         ▼           ▼  │         ▼           ▼  │         ▼           ▼  │ │
│  │  │  ┌─────────────┐     │  │  ┌─────────────┐     │  │  ┌─────────────┐     │ │ │
│  │  │  │   Hero      │     │  │  │   Canvas    │     │  │  │  Inspector  │     │ │ │
│  │  │  │   Section   │     │  │  │   (3D)      │     │  │  │   Panel     │     │ │ │
│  │  │  └──────┬──────┘     │  │  └──────┬──────┘     │  │  └──────┬──────┘     │ │ │
│  │  │         │              │  │         │              │  │         │              │ │ │
│  │  │         ▼              ▼  │         ▼              ▼  │         ▼              ▼  │ │
│  │  │  ┌─────────────┐  ┌─────┐ │  │  ┌─────────────┐  ┌─────┐ │  │  ┌─────────────┐  │ │ │
│  │  │  │   Works     │  │ ... │ │  │  │   Lab       │  │ ... │ │  │  │   Data      │  │ │ │
│  │  │  │   Grid      │  │     │ │  │  │   Tools    │  │     │ │  │  │   Viewer   │  │ │ │
│  │  │  └─────────────┘  └─────┘ │  │  └─────────────┘  └─────┘ │  │  └─────────────┘  │ │ │
│  │  └─────────────────────────┘  │  └─────────────────────────┘  │  └──────────────┘ │ │
│  │                                    │                              │        │         │ │
│  │             ┌──────────────────────┼──────────────────────┐    │        │         │ │
│  │             │                      │                    │    │        │         │ │
│  │             ▼                      ▼                    ▼    │        │         │ │
│  │  ┌─────────────────────────────────────────────────────────┐ │ │        │         │ │
│  │  │                    SHARED COMPONENTS                           │ │ │        │         │ │
│  │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │ │ │        │         │ │
│  │  │  │ TimeSlider  │  │  Inspector  │  │   BlogPost         │  │ │ │        │         │ │
│  │  │  │             │  │   Panel    │  │   Component        │  │ │ │        │         │ │
│  │  │  └─────────────┘  └─────────────┘  └─────────────────────┘  │ │ │        │         │ │
│  │  └─────────────────────────────────────────────────────────┘ │ │        │         │ │
│  └─────────────────────────────────────────────────────────────┘ │        │         │ │
│         │                                      │                    │          │         │ │
│         ▼                                      ▼                    ▼          │         │ │
│  ┌─────────────────┐                   ┌─────────────────┐          │         │ │
│  │  STYLES         │                   │  THREE.JS      │          │         │ │
│  │  Garden CSS     │                   │  Canvas        │          │         │ │
│  │  (programmatic)│               ┌───►│  (WebGL)       │◄───┐     │         │ │
│  └─────────────────┘               │   └─────────────────┘    │     │         │ │
│           │                          │                          │     │         │ │
│           └──────────┬───────────────┘                          │     │         │ │
│                      │                                          │     │         │ │
│                      ▼                                          ▼     ▼         │ │
│  ┌──────────────────────────────────────────────────────────────┐        │ │
│  │                         STATE MANAGEMENT                         │        │ │
│  │  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐    │        │ │
│  │  │ Server Atoms   │  │ Client Atoms   │  │  XTDB Queries   │    │        │ │
│  │  │ (source)      │  │ (mirrored)     │  │  (via Electric) │    │        │ │
│  │  └─────────────────┘  └─────────────────┘  └─────────────────┘    │        │ │
│  └──────────────────────────────────────────────────────────────┘        │ │
│                                                                            │ │
└────────────────────────────────────────────────────────────────────────────┘
```

---

## 🎨 Component Structure

### File Organization

```
src/portfolio/
├── electric/
│   ├── app.clj              # Main app with router
│   └── components.clj       # Reusable UI components
│
├── styles/
│   └── theme.clj            # Garden CSS definitions
│
├── threejs/
│   └── scene.clj            # Three.js scene components
│
└── sections/
    ├── hero.clj             # Hero section
    ├── works.clj            # Works section
    ├── blog.clj             # Blog section
    ├── cv.clj               # CV section
    ├── lab.clj              # Lab section
    ├── inspector.clj        # Inspector tools
    ├── process.clj          # Process section
    ├── os.clj               # OS section
    ├── gallery.clj          # Gallery section
    ├── terminal.clj         # Terminal section
    ├── likes.clj            # Likes section
    ├── minor.clj            # Minor section
    ├── gifts.clj            # Gifts section
    ├── talks.clj            # Talks section
    ├── ascii.clj            # ASCII art section
    └── academia.clj          # Academia section
```

---

## 📊 Component Catalog

### Layout Components

| Component | File | Description | Status |
|-----------|------|-------------|--------|
| `app` | `electric/app.clj` | Main app with router | ✅ Implemented |
| `header` | TBD | Site header with navigation | ⏳ Planned |
| `footer` | TBD | Site footer | ⏳ Planned |
| `layout` | TBD | Page layout wrapper | ⏳ Planned |

### Page Components

| Page | Route | File | Description | Status |
|------|-------|------|-------------|--------|
| Home | `/` | `electric/app.clj` | Main portfolio page | ✅ Implemented |
| Lab | `/lab` | `electric/app.clj` | Experimental playground | ✅ Implemented |
| Blog | `/blog` | `electric/app.clj` | Blog archive | ✅ Implemented |
| Inspector | `/inspector` | `electric/app.clj` | Debug/inspector tools | ✅ Implemented |
| CV | `/cv` | `sections/cv.clj` | CV/Resume page | ⏳ To Convert |
| Works | `/works` | `sections/works.clj` | Works/projects page | ⏳ To Convert |

### Shared Components

| Component | File | Description | Status |
|-----------|------|-------------|--------|
| `time-slider` | `electric/components.clj` | Bitemporal scrubber | ✅ Implemented |
| `inspector` | `electric/components.clj` | Object inspector | ✅ Implemented |
| `scratchpad` | `electric/components.clj` | Live code editor | ✅ Implemented |
| `blog-post` | `electric/components.clj` | Blog post display | ✅ Implemented |
| `threejs-canvas` | `threejs/scene.clj` | Three.js container | ✅ Implemented |

### Section Components (To Convert)

All files in `sections/` directory need to be converted from Squint/JS interop to Electric Hiccup.

| Component | File | Priority | Dependencies |
|-----------|------|----------|--------------|
| hero | `sections/hero.clj` | HIGH | Convex → XTDB |
| index | `sections/index.clj` | HIGH | Convex → XTDB |
| registry | `sections/registry.clj` | HIGH | Pure data (easy) |
| works | `sections/works.clj` | MEDIUM | Convex → XTDB |
| blog | `sections/blog.clj` | MEDIUM | Sanity client |
| cv | `sections/cv.clj` | MEDIUM | XTDB |
| gallery | `sections/gallery.clj` | MEDIUM | Three.js |
| terminal | `sections/terminal.clj` | MEDIUM | Custom |
| process | `sections/process.clj` | LOW | Animation |
| os | `sections/os.clj` | LOW | Three.js |
| likes | `sections/likes.clj` | LOW | Simple |
| minor | `sections/minor.clj` | LOW | Simple |
| gifts | `sections/gifts.clj` | LOW | Animation |
| talks | `sections/talks.clj` | LOW | Simple |
| ascii | `sections/ascii.clj` | LOW | Custom |
| academia | `sections/academia.clj` | LOW | Simple |

---

## 🎯 Routing

### Hash-Based Routing

```clojure
;; In portfolio.electric.app
defn app []
  (e/client
    (let [page (e/atom :home)]
      
      ;; Watch hash changes
      (e/Effect
        (fn []
          (let [handle-nav (fn []
                             (let [hash (-> js/window .-location .-hash (clojure.string/replace #"^#" ""))]
                               (reset! page (keyword (or hash "home")))))]
            (add-watch page :nav handle-nav)
            (.addEventListener js/window "hashchange" handle-nav)
            (handle-nav)
            #(do (remove-watch page :nav)
                 (.removeEventListener js/window "hashchange" handle-nav)))))
      
      ;; Render based on page
      (case @page
        :home [home-page]
        :lab [lab-page]
        :blog [blog-page]
        :inspector [inspector-page]
        [home-page]))))
```

### Route Table

| Hash | Page | Component |
|------|------|-----------|
| `#/` or hollow | Home | `home-page` |
| `#lab` | Lab | `lab-page` |
| `#blog` | Blog | `blog-page` |
| `#inspector` | Inspector | `inspector-page` |
| `#cv` | CV | TBD |
| `#works` | Works | TBD |
| `#gallery` | Gallery | TBD |
| `#terminal` | Terminal | TBD |

---

## 🎨 Styling System

### Garden CSS

**Approach**: Programmatic CSS generation from Clojure data structures

**File**: `src/portfolio/styles/theme.clj`

```clojure
(ns portfolio.styles.theme
  (:require [garden.def :refer [defstyles]]
            [garden.stylesheet :refer [at-media]]
            [garden.units :refer [px em rem percent]]))

(deftheme base
  [:#_* {:box-sizing :border-box}]
  [:body {:background-color "#0a0a0a"
          :color "#ffffff"
          :font-family "-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif"
          :margin 0
          :padding 0
          :min-height "100vh"}]
  
  ;; Tailwind-like utilities
  [:.text-white {:color "#ffffff"}]
  [:.text-gray-400 {:color "#9ca3af"}]
  [:.bg-gray-900 {:background-color "#111827"}]
  [:.p-4 {:padding (px 16)}]
  [:.mt-4 {:margin-top (px 16)}]
  [:.rounded {:border-radius (px 4)}]
  [:.grid {:display :grid}]
  [:.flex {:display :flex}])]
```

### Tailwind CSS (Optional)

Configured via CDN in `electric.edn`:

```clojure
:html-template
{:head [...]
 [:script {:src "https://cdn.tailwindcss.com"}]}
```

**Use**: Can be used alongside Garden for rapid prototyping

---

## 🖼️ Three.js Integration

### Architecture

```
Electric Components ↔ Three.js ↔ WebGL ↔ GPU
     │              │             │          │
     │              ▼             ▼          │
     │       Canvas Element    Renderer     │
     │              │             │          │
     ▼              ▼             ▼          │
Hiccup/DOM   Three.js Scene   WebGL Context
            boʻldi.shields.io
```

### Implementation Pattern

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
            ;; Create Three.js objects
            (let [s (js/THREE.Scene.)
                  c (js/THREE.PerspectiveCamera. 75 (/ (.-innerWidth js/window) (.-innerHeight js/window)) 0.1 1000)
                  r (js/THREE.WebGLRenderer. #js {:antialias true})]
              
              ;; Setup
              (set! (.-background s) (js/THREE.Color. 0x0a0a0a))
              (set! (.-size r) #js {:width (.-innerWidth js/window) :height (.-innerHeight js/window)})
              (.appendChild el (.-domElement r))
              
              ;; Add lights, objects, etc.
              (let [light (js/THREE.AmbientLight. 0xffffff 0.5)]
                (.add s light))
              
              ;; Store refs
              (reset! scene s)
              (reset! camera c)
              (reset! renderer r)
              
              ;; Animation loop
              (let [animate (fn []
                              (requestAnimationFrame animate)
                              (.render r s))]
                (animate))
              
              ;; Handle resize
              (let [handle-resize (fn []
                                    (set! (.-width r) (.-innerWidth js/window))
                                    (set! (.-height r) (.-innerHeight js/window))
                                    (.render r s))]
                (.addEventListener js/window "resize" handle-resize)
                #(.removeEventListener js/window "resize" handle-resize)))))
          #()))
      
      (e/div {:ref container :class "w-full h-full"}))))
```

### Scene Components

| Component | Description | Status |
|-----------|-------------|--------|
| `main-scene` | Primary 3D scene | ✅ Implemented |
| `collaborative-canvas` | Multiplayer 3D canvas | ⏳ Planned |
| `spatial-notes-scene` | 3D notes visualization | ⏳ Planned |
| `time-travel-scene` | Time-travel visualization | ⏳ Planned |

---

## ⚡ State Management

### Electric Atoms

**Pattern**: Server atoms are the source of truth, client atoms are automatic mirrors

```clojure
;; Server-side (portfolio.system)
(def server-state (atom {:portfolio/loading true}))

;; Client-side (any component)
(defn loading-indicator []
  (e/client
    (let [state (e/atom nil)]
      (e/Effect
        (fn []
          (e/server
            (reset! state @server-state))
          #()))
      (when (:portfolio/loading @state)
        (e/div "Loading...")))))
```

### Data Flow

```
User Interaction (Client)
     │
     ▼
┌─────────────────┐
│   Electric      │  ←─ Event (click, input)
│   (e/client)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Server        │  ←─ (e/server ...) call
│   (e/server)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   XTDB          │  ←─ Query/Transaction
│   Database      │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Server Atom   │  ←─ State updated
│   (source)      │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Differential  │
│   Calculation   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   WebSocket     │  ←─ Delta message
│   Message       │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Client Atom   │  ←─ Apply delta
│   (mirrored)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   React         │  ←─ Re-render
│   (Electric)    │
└─────────────────┘
```

---

## 🔧 Implementation Patterns

### Pattern 1: Simple Component

```clojure
defn simple-component []
  (e/client
    (e/div {:class "my-component"}
      (e/h1 "Hello")
      (e/p "This is a simple component"))))
```

### Pattern 2: Stateful Component

```clojure
defn stateful-component []
  (e/client
    (let [count (e/atom 0)]
      (e/div
        (e/p "Count: " @count)
        (e/button
          {:onClick #(swap! count inc)}
          "Increment")))))
```

### Pattern 3: Server Data Component

```clojure
defn server-data-component []
  (e/client
    (let [data (e/atom nil)]
      (e/Effect
        (fn []
          (e/server
            (reset! data (get-data-from-server)))
          #()))
      (if @data
        (e/div (pr-str @data))
        (e/div "Loading...")))))

(defn get-data-from-server []
  (e/server
    (db/get-portfolio-items)))
```

### Pattern 4: Event Handler

```clojure
defn interactive-component []
  (e/client
    (let [hovered (e/atom false)]
      (e/div
        {:class (if @hovered "bg-blue-500" "bg-gray-500")
          :onMouseEnter #(reset! hovered true)
          :onMouseLeave #(reset! hovered false)
          :onClick #(e/server (handle-click))}
        "Click me"))))

defn handle-click []
  (e/server
    (println "Button clicked")
    (db/add-click-event)))
```

### Pattern 5: Three.js Component

```clojure
defn threejs-component []
  (e/client
    (let [container (e/ref nil)]
      (e/Effect
        (fn []
          (when-let [el @container]
            (let [scene (js/THREE.Scene.)
                  camera (js/THREE.PerspectiveCamera.)
                  renderer (js/THREE.WebGLRenderer.)]
              ;; Setup Three.js
              (.appendChild el (.-domElement renderer))
              
              ;; Cleanup on unmount
              #(.removeChild el (.-domElement renderer))))
          #()))
      (e/div {:ref container}))))
```

### Pattern 6: Cross-Boundary Function

```clojure
;; Server-side definition
defn get-time []
  (e/server
    (java.util.Date.)))

;; Client-side usage
defn time-display []
  (e/client
    (let [time (e/atom nil)]
      (e/Effect
        (fn []
          (e/server
            (reset! time (get-time)))
          #()))
      (e/div "Current time: " @time)))
```

---

## 🧪 Testing Strategy

### Test Pyramid

```
            ┌──────────┐
            │  E2E     │  5%  Browser automation
            └──────────┘
                ▲
                │
            ┌──────────┐
            │Integration│ 20%  Server-client interaction
            └──────────┘
                ▲
                │
            ┌──────────┐
            │  Unit    │ 75%  Individual functions
            └──────────┘
```

### Test Tools

| Tool | Purpose | Integration |
|------|---------|-------------|
| clojure.test | Unit tests | Native |
| doo | Browser tests | Via karma |
| shadow-cljs | Test compilation | If needed |

### Example Tests

```clojure
;; Unit test (server-side)
(ns portfolio.electric.app-test
  (:require [clojure.test :refer [deftest is]]
            [portfolio.electric.app :as app]))

(deftest app-initial-state
  (is (= :home (app/get-initial-page))))

;; Integration test (cross-boundary)
(deftest counter-integration
  (let [server-atom (atom 0)
        client-atom (app/get-client-atom server-atom)]
    (swap! server-atom inc)
    ;; Electric should auto-sync
    (is (= 1 @client-atom))))
```

---

## 📚 Standards & Guidelines

### Naming Conventions

| Entity | Convention | Example |
|--------|------------|---------|
| Namespaces | kebab-case | `portfolio.electric.app` |
| Functions | kebab-case | `get-portfolio-items` |
| Variables | kebab-case | `portfolio-state` |
| Atoms | kebab-case | `current-page` |
| CSS classes | kebab-case | `.hero-section` |
| IDs | kebab-case | `main-canvas` |

### File Organization

```
src/portfolio/
├── electric/           # Electric-specific code
│   ├── app.clj         # Main app
│   └── components.clj  # Components
├── styles/             # CSS/styling
│   └── theme.clj       # Garden themes
├── threejs/            # Three.js code
│   └── scene.clj       # Scene definitions
├── db/                 # Database layer
│   └── queries.clj     # XTDB queries
├── sections/           # Page sections
│   ├── hero.clj        # Hero section
│   └── ...
└── data/               # Static data
    └── content.clj     # Content definitions
```

### Code Style

- **Indentation**: 2 spaces
- **Line length**: 100 characters max
- **Comments**: Use `;;` for line comments, `;;;` for section headers
- **Docstrings**: Required for all public functions
- **Metadata**: Use `:private` for internal functions

---

## 🎯 Future Enhancements

### Priority 1
- [ ] WebGPU integration alongside Three.js
- [ ] Semantic zoom implementation
- [ ] Collaborative editing

### Priority 2
- [ ] Offline-first with service worker
- [ ] Lazy loading for sections
- [ ] Code splitting for larger pages

### Priority 3
- [ ] WebAssembly integration for performance
- [ ] AR/VR support (WebXR)
- [ ] Mobile-specific optimizations

---

## ✅ Acceptance Criteria

This subspec is **complete** when:

- [x] Component hierarchy defined
- [x] Routing system implemented
- [x] Styling system configured
- [x] Three.js integration works
- [x] State management patterns documented
- [x] Implementation patterns cataloged
- [x] Testing strategy defined
- [ ] All section components converted to Electric
- [ ] Performance benchmarks met
- [ ] Accessibility audit passed

---

## 🔗 Related

- **Parent**: `00-projectile.md` (Projectile spec)
- **Sibling**: `01-electric-runtime.md` (Electric runtime)
- **Sibling**: `02-xtdb-schema.md` (XTDB schema)
- **Reference**: Electric Clojure [Hiccup](https://github.com/weavejester/hiccup)
- **Reference**: Three.js [Documentation](https://threejs.org/docs/)
- **Reference**: Garden [Documentation](https://github.com/noprompt/garden)
