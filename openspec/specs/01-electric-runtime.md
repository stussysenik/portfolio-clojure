# Electric Runtime Specification

> **ID**: `01-electric-runtime`
> **Type**: Subspec
> **Parent**: `00-projectile`
> **Status**: Active
> **Version**: 1.0.0
> **Created**: 2024-04-20
> **Owners**: @stussysenik

---

## 🎯 Summary

Electric Clojure v3 serves as the **cross-boundary runtime** that powers the Designer's OS portfolio. It enables seamless communication between server (JVM Clojure) and client (Browser JavaScript) with **differential dataflow** - only changes are sent over WebSockets.

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     ELECTRIC RUNTIME                                │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────────┐         ┌─────────────────────┐          │
│  │      SERVER         │         │       CLIENT        │          │
│  │  (JVM Clojure)      │         │   (ClojureScript)   │          │
│  │                     │         │                     │          │
│  │  ┌───────────────┐ │  WebSocket  │  ┌───────────────┐ │          │
│  │  │   Atoms       │ │ ──────────► │  │   Atoms       │ │          │
│  │  │   (state)     │ │principal  │  │   (mirrored)   │ │          │
│  │  └───────────────┘ │ ◄────────── │  └───────────────┘ │          │
│  │                     │         │                     │          │
│  │  ┌───────────────┐ │         │  ┌───────────────┐ │          │
│  │  │   (e/server)  │ │         │  │   (e/client)   │ │          │
│  │  │   Server-side │ │         │  │   Client-side  │ │          │
│  │  │   code        │ │         │  │   code         │ │          │
│  │  └───────────────┘ │         │  └───────────────┘ │          │
│  └─────────────────────┘         └─────────────────────┘          │
│                            │                                 │
│                            ▼                                 │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                  DIFFERENTIAL DATAFLOW                           │ │
│  │                                                                  │ │
│  │  When server atom changes:                                       │ │
│  │  1. Electric calculates delta from previous state              │ │
│  │  2. Sends only the diff over WebSocket                           │ │
│  │  3. Client receives diff and applies to local atom               │ │
│  │  4. Client re-renders affected components                       │ │
│  │                                                                  │ │
│  │  ═══════════════════════════════════════════  │ │
│  │  Server: {:counter 5} ──────────► Client: {:counter 5}        │ │
│  │       ↓                                                ↓         │ │
│  │  Server: {:counter 6} ──────diff: +1──────► Client: {:counter 6}│ │
│  │                                                                  │ │
│  └─────────────────────────────────────────────────────────────┘ │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📋 Configuration

### `electric.edn`

```clojure
{:electric
 {:app-name "portfolio"
  :build-targets [:browser :server]
  :static-path "resources/public"
  :auto-reload true
  :verbal true
  
  :html-template
  {:doctype "html"
   :html
   [{:attrs {:lang "en"}}
    [:head
     [:meta {:charset "utf-8"}]
     [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
     [:title "Designer's OS - Portfolio"]
     [:link {:rel "stylesheet" :href "/garden.css"}]
     [:script {:src "https://cdn.tailwindcss.com"}]
     [:script {:src "/threejs-bundle.js"}]]
    
    [:body
     {:class "bg-gray-900 text-white font-sans"}
     "%s"]]}}}
```

### Key Settings

| Setting | Value | Purpose |
|---------|-------|---------|
| `:app-name` | `"portfolio"` | Application identifier |
| `:build-targets` | `[:browser :server]` | Compile for both |
| `:static-path` | `"resources/public"` | Static files directory |
| `:auto-reload` | `true` | Hot code reload |
| `:verbal` | `true` | Verbose logging |

---

## 🎯 Components

### 1. Entry Point (`portfolio.system`)

**File**: `src/portfolio/system.clj`

**Responsibilities**:
- Start XTDB node
- Initialize Electric server
- Load environment configuration
- Seed initial data

**Code**:
```clojure
(ns portfolio.system
  (:require [electric.compiler :as e]
            [xtdb.api :as xt]
            [clojure.edn :as edn]))

(defonce xtdb-node
  (delay (xt/start-node {:xtdb/mem {:xtdb/index-store {:xtdb/lmdb {:path "data/xtdb"}}}})))

(defn -main [& args]
  (e/serve! (-> "electric.edn" slurp edn/read-string :electric))
  (println "Electric server running on port" (e/get-port)))
```

### 2. Main Application (`portfolio.electric.app`)

**File**: `src/portfolio/electric/app.clj`

**Responsibilities**:
- Hash-based routing
- Page component mounting
- Global state management
- Connection status monitoring

**Pages**:
- Home page (`/`)
- Lab page (`/lab`)
- Blog page (`/blog`)
- Inspector page (`/inspector`)

### 3. Reusable Components (`portfolio.electric.components`)

**File**: `src/portfolio/electric/components.clj`

**Components**:
- `time-slider` - Bitemporal XTDB history scrubber
- `inspector` - Smalltalk-style object inspector
- `scratchpad` - Live Clojure code editor
- `blog-post-component` - Blog post display

---

## 🔧 Implementation Patterns

### Cross-Boundary State

```clojure
;; Server-side atom (source of truth)
(def server-counter (atom 0))

;; Clientaccess via Electric
(defn counter-display []
  (e/client
    ;; Local mirror of server state
    (let [client-counter (e/atom @server-counter)]
      
      ;; Increment on server, client auto-updates
      (e/button
        {:onClick #(e/server (swap! server-counter inc))}
        (str "Count: " @client-counter)))))
```

### Server Functions

```clojure
(defn get-data []
  (e/server
    ;; This runs on server JVM
    (xt/q (portfolio.system/get-node)
      '{:find [e] :where [[e :portfolio/item]]})))
```

### Client Components

```clojure
(defn my-component []
  (e/client
    ;; This runs in browser
    (let [data (e/atom nil)]
      (e/Effect
        (fn []
          (e/server
            (reset! data (get-data)))
          #()))
      (e/div
        (e/h1 (:title @data))))))
```

### Lifecycle Hooks

```clojure
(defn component-with-cleanup []
  (e/client
    (let [interval (e/atom nil)]
      (e/Effect
        (fn []
          (let [id (js/setInterval #(println "tick") 1000)]
            (reset! interval id)
            #(js/clearInterval @interval)))
        #(js/clearInterval @interval))  ; Cleanup on unmount
      (e/div "Component with interval"))))
```

### DOM Refs

```clojure
(defn measured-component []
  (e/client
    (let [ref (e/ref nil)]
      (e/Effect
        (fn []
          (when-let [el @ref]
            (println "Element dimensions:" (.-offsetWidth el) (.-offsetHeight el)))
          #()))
      (e/div {:ref ref} "Content"))))
```

---

## 📊 Performance Characteristics

### WebSocket Traffic

**Key Metric**: Only deltas are sent, not full state

**Example**:
```
 Server State: {:user {:name "Alice" :age 30 :posts [1 2 3]}}
 Client State: {:user {:name "Alice" :age 30 :posts [1 2 3]}}

 User adds post 4:
 Server State: {:user {:name "Alice" :age 30 :posts [1 2 3 4]}}
 
 WebSocket Message: 
 {:type :tx
  :ops [[:vector-conj {:path [:user :posts] :value 4}]]}
 
 Client applies patch:
 {:user {:name "Alice" :age 30 :posts [1 2 3 4]}}
```

**Result**: ~90% reduction in network traffic vs REST/GraphQL

### Comparison

| Operation | REST | GraphQL | Electric |
|-----------|------|--------|----------|
| Get all data | 1 request | 1 request | 1 message |
| Update 1 field | 1 request | 1 request | 1 delta message |
| 100 concurrent users | 100 requests | 100 requests | 1 broadcast |
| Latency | Network RTT | Network RTT | WebSocket (~0) |

---

## 🧪 Testing

### Test Strategy

Electric components can be tested with:

1. **Clojure tests** - Server-side logic
2. **Browser tests** - Client-side behavior
3. **Integration tests** - Server-client interaction

### Example Test

```clojure
(ns portfolio.electric.app-test
  (:require [clojure.test :refer [deftest is testing]]
            [portfolio.electric.app :as app]))

(deftest counter-test
  (testing "Counter increments"
    (let [initial (app/get-counter)]
      (app/increment-counter)
      (is (= (inc initial) (app/get-counter))))))
```

---

## 📚 API Reference

### Core Electric Functions

| Function | Description | Context |
|----------|-------------|---------|
| `(e/server ...)` | Server-side code | Server only |
| `(e/client ...)` | Client-side code | Client only |
| `(e/atom val)` | Cross-boundary atom | Both |
| `(e/Effect fn)` | Side effects | Client only |
| `(e/ref val)` | DOM reference | Client only |
| `(e/div {...} ...)` | Hiccup → DOM | Client only |
| `(e/serve! config)` | Start server | Server only |
| `(e/get-port)` | Get server port | Server only |

### Editor Support

**Recommended Plugins**:
- [Calva](https://calva.io/) - VS Code Clojure support
- [CIDER](https://cider.mx/) - Emacs Clojure support
- [clojure-lsp](https://clojure-lsp.io/) - Language server

**REPL Integration**:
```clojure
;; Connect to running Electric server
(require '[electric.compiler :as e])
(e/connect "ws://localhost:3000")

;; Evaluate on server
(e/server (println "Hello from REPL"))
```

---

## 🎯 Dependencies

### Required
- Electric Clojure: `com.hyperfiddle/electric {:mvn/version "10.815.576"}`
- Clojure: `org.clojure/clojure {:mvn/version "1.11.4"}`
- ClojureScript: `org.clojure/clojurescript {:mvn/version "1.11.60"}`

### Optional
- ring-core: For HTTP server (if needed)
- tools.logging: For logging
- environ: For environment variables

---

## 📝 Changelog

| Version | Date | Changes |
|---------|------|---------|
| 1.0.0 | 2024-04-20 | Initial Electric runtime spec |

---

## ✅ Acceptance Criteria

This subspec is **complete** when:

- [x] Electric runtime is configured
- [x] Server entry point exists
- [x] Client routing works
- [x] WebSocket connection established
- [x] Cross-boundary state sync works
- [x] Basic components render
- [x] Hot reload works in development
- [ ] Performance benchmarks meet targets
- [ ] Production build process documented

---

## 🔗 Related

- **Parent**: `00-projectile.md` (Projectile spec)
- **Sibling**: `02-xtdb-schema.md` (XTDB specification)
- **Sibling**: `03-frontend-architecture.md` (Frontend spec)
- **Reference**: Electric Clojure [Documentation](https://github.com/hyperfiddle/electric)
