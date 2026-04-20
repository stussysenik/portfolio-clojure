# Migration Plan Specification

> **ID**: `04-migration-plan`
> **Type**: Subspec
> **Parent**: `00-projectile`
> **Status**: Active
> **Version**: 1.0.0
> **Created**: 2024-04-20
> **Owners**: @stussysenik

---

## 🎯 Summary

This specification details the **migration from Squint-compiled ClojureScript library** (dependent on portfolio-forever Svelte project) to a **standalone Electric Clojure + XTDB application**.

---

## 📜 Background

### Before (Squint Era)

```
┌─────────────────────┐       ┌─────────────────────┐
│  portfolio-forever  │       │  portfolio-clojure  │
│  (SvelteKit)         │       │  (ClojureScript)     │
│                     │       │                     │
│  src/               │       │  src/lib/clj/       │
│  └── lib/           │◄──────│     portfolio/     │
│      └── clj/ ──────┘ SYMLINK│  ├── sections/       │
│                     │       │  ├── data/           │
│  package.json       │       │  └── ... 54 .cljs  │
│  squint.edn         │       │                     │
└─────────────────────┘       └────────┬────────────┘
                                           │
                                           ▼
                                ┌─────────────────────┐
                                │   Compiled .mjs    │
                                │   (ES Modules)    │
                                └─────────────────────┘
```

**Problems**:
- Dependency on Svelte project
- Squint only compiles CLJS → MJS (no server-side)
- No built-in state management
- Manual synchronization needed
- No real-time capabilities

### After (Electric Era)

```
┌─────────────────────────────────────────────────────────────┐
│                    portfolio-clojure                           │
│  (Standalone Electric Clojure Application)                   │
│                                                                 │
│  ┌─────────────────────┐     ┌─────────────────────┐        │
│  │   Electric Server   │     │   Electric Client   │        │
│  │   (JVM Clojure)     │◄────►│   (Browser CLJS)    │        │
│  └────────────┬────────┘     └────────────┬────────┘        │
│               │                               │                  │
│               ▼                               ▼                  │
│  ┌─────────────────────┐     ┌─────────────────────┐        │
│  │      XTDB v2        │     │    Three.js         │        │
│  │   Bitemporal DB     │     │    WebGL/Three.js   │        │
│  └─────────────────────┘     └─────────────────────┘        │
└─────────────────────────────────────────────────────────────┘
```

**Benefits**:
- Fully independent application
- Server + client in one codebase
- Built-in real-time via WebSockets
- Differential dataflow (automatic sync)
- Bitemporal database (time travel)

---

## 🗺️ Migration Phases

### Phase 0: Preparation ✅ COMPLETE

**Duration**: 1 day
**Goal**: Understand the codebase and plan migration

- [x] Audit portfolio-forever dependencies
- [x] Inventory all .cljs files (54 files)
- [x] Identify Convex subscriptions to replace
- [x] Map JS interop patterns
- [x] Design new architecture
- [x] Create MIGRATION.md

---

### Phase 1: Foundation ✅ COMPLETE

**Duration**: 1 week
**Goal**: Establish Electric + XTDB foundation

- [x] Remove Squint configuration (`squint.edn`, `package.json`)
- [x] Add Electric configuration (`deps.edn`, `electric.edn`, `xtdb.edn`)
- [x] Rename `.cljs` files to `.clj` (42 files)
- [x] Create `portfolio/system.clj` (Electric + XTDB entry)
- [x] Create `portfolio/db/queries.clj` (XTDB query layer)
- [x] Create `portfolio/electric/app.clj` (Main app + routing)
- [x] Create `portfolio/electric/components.clj` (Shared components)
- [x] Create `portfolio/styles/theme.clj` (Garden CSS)
- [x] Create `portfolio/threejs/scene.clj` (Three.js integration)
- [x] Create `portfolio/sanity/client.clj` (CMS client)
- [x] Create `portfolio/wasm/loader.clj` (WASM management)
- [x] Add Dockerfile
- [x] Add build script
- [x] Update documentation

**Commit**: `dd2f4be` - Merge feat/electric-migration

---

### Phase 2: Component Migration 🔄 IN PROGRESS

**Duration**: 3 weeks
**Goal**: Convert all existing .clj files to Electric

#### Migration Strategy

**Pattern Conversion Table**:

| Before (Squint) | After (Electric) | Notes |
|----------------|-----------------|-------|
| `(defn f [] #js {...})` | `(e/client (e/div {...} ...))` | Replace JS object with Hiccup |
| `(js* "import..." (-> x .y))` | `(e/server (xt/q node query))` | Replace JS interop with Electric |
| `(ags obj "key")` | `(get obj :key)` or `(:key obj)` | Use Clojure maps |
| `( sis/aset obj "k" v)` | `,,(assoc obj :k v)` | Use Clojure maps |
| Convex subscriptions | XTDB queries | Via `portfolio.db.queries` |

#### File-by-File Plan

**High Priority (Week 1)**:

1. **`core.clj`** - Main utilities
   - Remove Squint-specific code
   - Remove JS interop
   - Add Electric namespace
   - Test in isolation

2. **`sections/registry.clj`** - Section metadata
   - Already pure Clojure data
   - Should work as-is
   - Verify in Electric context

3. **`sections/hero.clj`** - Hero section
   - **PROOF OF CONCEPT** - First full conversion
   - Replace Convex with XTDB
   - Replace JS interop with Hiccup
   - Connect to system

4. **`sections/index.clj`** - Main index
   - Uses registry
   - Coordinates sections
   - Critical for app to work

**Medium Priority (Week 2)**:

5. `sections/works.clj` - Works section
6. `sections/blog.clj` - Blog section
7. `sections/cv.clj` - CV section
8. `sections/gallery.clj` - Gallery
9. `components/donut.clj` - ASCII donut
10. `components/works_table.clj` - Works table

**Medium Priority (Week 3)**:

11. `sections/terminal.clj` - Terminal
12. `sections/process.clj` - Process
13. `sections/os.clj` - OS
14. `sections/labs.clj` - Labs
15. `sections/likes.clj` - Likes
16. `sections/minor.clj` - Minor
17. `sections/gifts.clj` - Gifts
18. `sections/talks.clj` - Talks
19. `sections/ascii.clj` - ASCII
20. `sections/academia.clj` - Academia

**Low Priority**:

21. `stores/*.clj` - State management
22. `admin/*.clj` - Admin features
23. `command_os/*.clj` - Command system
24. `convex/client.clj` - Replace entirely with XTDB

#### Conversion Checklist per File

For each file, perform:

- [ ] Add `(set! *electric* true)` at top
- [ ] Replace `js*` with `(e/server ...)` or `(e/client ...)`
- [ ] Replace `#js {...}` with `(e/div {...} ...)` Hiccup
- [ ] Replace `(aget obj "key")` with `(:key obj)` or `(get obj :key)`
- [ ] Replace `(aset obj "key" val)` with `(assoc obj :key val)`
- [ ] Replace `js/Object` with Clojure maps
- [ ] Replace `js/Array` with Clojure vectors
- [ ] Replace Convex calls with XTDB queries via `portfolio.db.queries`
- [ ] Add `(e/Effect ...)` for lifecycle management
- [ ] Replace event handlers: `onClick` → `:onClick` (keyword)
- [ ] Test component renders correctly
- [ ] Test component interacts correctly

---

### Phase 3: Advanced Features ⏳ NOT STARTED

**Duration**: 2 weeks
**Goal**: Implement unique Designer's OS features

| Feature | Complexity | Priority | Dependencies |
|---------|------------|----------|--------------|
| Time Slider | Medium | High | XTDB bitemporal |
| Property Inspector | Medium | High | Electric atoms |
| Spatial Notes | High | Medium | Three.js + XTDB |
| Live Edit Mode | Medium | Medium | Electric state |
| Multiplayer | Low | Medium | Electric built-in |
| Semantic Zoom | High | Low | Three.js camera |
| Guest Mode | Medium | Low | Spatial Notes |
| WebGPU Scene | High | Low | WebGPU API |
| WASM Integration | High | Medium | WASM loader |

#### Implementation Details

**Time Slider**:
```clojure
(defn time-slider []
  (e/client
    (let [date (e/atom (java.util.Date.))
          items (e/atom [])]
      (e/Effect
        (fn []
          (add-watch date :update-items
            (fn [_ _ _ new-date]
              (e/server
                (reset! items (db/get-portfolio-as-of new-date)))))
          #(remove-watch date :update-items)))
      (e/input
        {:type "range"
         :min 0
         :max 100
         :onChange (fn [e] (let [value (/ (js/parseInt (-> e .-target .-value)) 100)]
                            ;; Map to date range
                            ))})
      (e/div (map render-item @items)))))
```

**Property Inspector**:
```clojure
(defn inspector []
  (e/client
    (let [selected (e/atom nil)]
      (e/div
        {:onClick (fn [e] (when (.-ctrlKey e) (reset! selected e)))
         :style {:position :fixed :bottom 0 :right 0}}
        (when @selected
          (e/div
            (e/h3 "Inspector")
            (e/pre (pr-str @selected))))))))
```

**Spatial Notes**:
- Store notes in XTDB with x, y, z coordinates
- Render using Three.js
- Allow editing in 3D space
- Persist to XTDB on change

---

### Phase 4: Deployment & Polish ⏳ NOT STARTED

**Duration**: 1 week
**Goal**: Deploy to production and polish

| Task | Priority | Notes |
|------|----------|-------|
| Railway deployment | High | Primary hosting |
| Fly.io deployment | High | Secondary hosting |
| Docker optimization | Medium | Smaller images |
| CI/CD pipeline | Medium | GitHub Actions |
| Monitoring | Medium | Metrics, logging |
| SEO | Medium | Metadata, sitemap |
| Performance optimization | Medium | Bundle analysis |
| Accessibility audit | High | a11y compliance |
| Cross-browser testing | High | Chrome, Firefox, Safari |
| Mobile responsiveness | High | All devices |

---

## 🔧 Conversion Examples

### Example 1: Simple Data Function

**Before (Squint)**:
```clojure
(ns portfolio.data.content)

def skill-categories #{"design" "technology" "art"}

def skills
  [{:name "Motion Design" :category "design"}]
```

**After (Electric)**:
```clojure
(ns portfolio.data.content)

(set! *electric* true)

def skill-categories #{"design" "technology" "art"}

def skills
  [{:name "Motion Design" :category "design"}]
```

**Changes**:
- Added `(set! *electric* true)`
- No other changes needed (pure Clojure data)

---

### Example 2: Component with JS Interop

**Before (Squint)**:
```clojure
(ns portfolio.sections.hero)

(js* "import { api } from '$lib/app-shims'" )

defn format-profile-data [data default-profile]
  (if (and data (aget data "profile"))
    (let [p (aget data "profile")]
      #js {:name (or (aget p "name") (aget default-profile "name"))})
    default-profile))
```

**After (Electric)**:
```clojure
(ns portfolio.sections.hero
  (:require [portfolio.db.queries :as db]))

(set! *electric* true)

defn format-profile-data [data default-profile]
  (if (and data (:profile data))
    (let [p (:profile data)]
      {:name (or (:name p) (:name default-profile))})
    default-profile))

(defn get-profile []
  (e/server
    (db/get-cv-data)))

(defn profile-component []
  (e/client
    (let [profile (e/atom nil)]
      (e/Effect
        (fn []
          (e/server
            (reset! profile (get-profile)))
          #()))
      (when @profile
        (e/div
          (e/h1 (:name @profile)))))))
```

**Changes**:
- Replaced `js*` with `:require`
- Replaced `#js {...}` with Clojure map `{}`
- Replaced `(aget obj "key")` with `(:key obj)`
- Added Electric wrappers
- Created server function
- Created client component

---

### Example 3: Convex Subscription → XTDB Query

**Before (Squint + Convex)**:
```clojure
(defn setup-hero-subscriptions [client callbacks]
  (let [on-profile (aget callbacks "onProfile")
        api (js* "api")
        unsub (.onUpdate client (aget api "cv" "getVisibleCV") #js {}
                       (fn [data] (when on-profile (on-profile data))))]
    (fn [] (unsub))))
```

**After (Electric + XTDB)**:
```clojure
(defn use-profile-data [on-profile]
  (e/server
    (let [profile (db/get-cv-data)]
      (when on-profile (on-profile profile)))))

;; Usage in component:
(e/client
  (let [profile (e/atom nil)]
    (e/Effect
      (fn []
        (e/server
          (use-profile-data (fn [data] (reset! profile data))))
        #()))
    (when @profile
      (e/div (pr-str @profile)))))
```

**Changes**:
- Replaced Convex subscription with XTDB query
- Replaced callback with Electric atom
- Simplified API (no unsub needed, Electric handles cleanup)

---

## 📊 Testing Strategy

### Phase 2 Testing

**Unit Tests** (server-side):
```clojure
(ns portfolio.sections.hero-test
  (:require [clojure.test :refer [deftest is]]
            [portfolio.sections.hero :as hero]))

(deftest test-format-profile-data
  (is (= {:name "Test"} (hero/format-profile-data {:profile {:name "Test"}} {}))))
```

**Integration Tests** (cross-boundary):
```clojure
(deftest test-hero-component
  (let [result (render-component [hero/profile-component])]
    (is (.contains? result "name"))))
```

**Manual Testing**:
1. Start Electric server
2. Open browser to http://localhost:3000
3. Verify each converted component renders
4. Test interactions
5. Check console for errors

---

## 🎯 Risk Mitigation

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|------------|
| Electric incompatibility | Medium | High | Test each file in isolation |
| XTDB query errors | Medium | Medium | Test all queries before migration |
| Three.js integration issues | Medium | Medium | Test Three.js separately first |
| Performance regression | Low | High | Benchmark before and after |
| Data loss during migration | Low | High | Backup XTDB data, verify queries |
| Scope creep in Phase 2 | High | Medium | Strict 3-week limit |

---

## 📁 File Tracking

### Migration Status

| Category | Total | Done | Remaining | % Complete |
|----------|-------|------|-----------|------------|
| Infrastructure | 12 | 12 | 0 | 100% |
| Data | 5 | 5 | 0 | 100% |
| High Priority | 4 | 0 | 4 | 0% |
| Medium Priority | 12 | 0 | 12 | 0% |
| Low Priority | 19 | 0 | 19 | 0% |
| **Total** | **52** | **21** | **31** | **40%** |

### Individual Files

See `PROGRESS.md` for detailed file-by-file tracking.

---

## ✅ Acceptance Criteria

This subspec is **complete** when:

- [x] Phase 0 preparation done
- [x] Phase 1 foundation established
- [ ] All 31 remaining files converted
- [ ] All tests passing
- [ ] All pages render correctly
- [ ] All interactions work
- [ ] Performance benchmarks maintained
- [ ] Documentation updated

---

## 🔗 Related

- **Parent**: `00-projectile.md` (Projectile spec)
- **Documentation**: `PROGRESS.md` (Development progress)
- **Documentation**: `MIGRATION.md` (Detailed migration guide)
- **Reference**: Electric Clojure [Migration Guide](https://github.com/hyperfiddle/electric)
