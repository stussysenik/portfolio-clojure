# Technology Stack

> The complete technology stack for **portfolio-clojure** - A Designer's OS built with Electric Clojure + XTDB

---

## 🏗️ Core Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        APPLICATION LAYERS                            │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                         PRESENTATION                              │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐    │ │
│  │  │ Electric    │  │ Three.js    │  │ Garden CSS          │    │ │
│  │  │ Clojure v3  │  │ WebGL       │  │ Programmatic        │    │ │
│  │  │              │  │ Rendering   │  │ Styling             │    │ │
│  │  └─────────────┘  └─────────────┘  └─────────────────────┘    │ │
│  │                      ║                   ║                         │ │
│  │                      ▼                   ▼                         │ │
│  │  ┌─────────────────────────────────────────────────────────┐ │ │
│  │  │                    BUSINESS LOGIC                           │ │ │
│  │  │  Clojure (JVM) - Atoms, Functions, Dataflow                │ │ │
│  │  └─────────────────────────────────────────────────────────┘ │ │
│  │                      ║                                         │ │
│  │                      ▼                                         │ │
│  │  ┌─────────────────────────────────────────────────────────┐ │ │
│  │  │                      DATA                                  │ │ │
│  │  │  ┌─────────────┐  ┌─────────────┐                      │ │ │
│  │  │  │ XTDB v2     │  │ Sanity.io   │                      │ │ │
│  │  │  │ Bitemporal  │  │ CMS         │                      │ │ │
│  │  │  │ Database   │  │ Blog       │                      │ │ │
│  │  │  └─────────────┘  └─────────────┘                      │ │ │
│  │  │  ┌─────────────┐                                      │ │ │
│  │  │  │  WASM       │  │                                      │ │ │
│  │  │  │  Ada +      │  │                                      │ │ │
│  │  │  │  Fortran    │  │                                      │ │ │
│  │  │  └─────────────┘                                      │ │ │
│  │  └─────────────────────────────────────────────────────────┘ │ │
│  └─────────────────────────────────────────────────────────────┘ │
│                                    ║                                 │
│                                    ▼                                 │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                      INFRASTRUCTURE                             │ │
│  │  │Electric Runtime│  │Docker│  │Nix│  │Railway│  │Fly.io│   │ │
│  └─────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🎯 Technology Choices

### Why These Technologies?

| Technology | Purpose | Why Not Alternatives? |
|------------|---------|---------------------|
| **Electric Clojure** | Full-stack runtime | Erases network boundary, differential dataflow, no manual sync |
| **XTDB** | Bitemporal database | Time travel, history, undo - impossible with standard SQL |
| **Three.js** | 3D rendering | Mature, widely supported, works with Electric |
| **Garden** | CSS generation | Programmatic CSS from Clojure, no runtime overhead |
| **Sanity.io** | Blog CMS | Excellent API, GROQ query language, headless |
| **WASM** | Ada/Fortran compute | Browser-based high-performance computation |
| **Docker** | Containerization | Universal deployment, reproducible environments |
| **Nix** | Development environment | Reproducible, declarative, multi-language support |

---

## 📦 Dependencies

### Electric Stack

```clojure
;; deps.edn
{:deps
 {com.hyperfiddle/electric {:mvn/version "10.815.576"}  ; Electric runtime
  xtdb/xtdb-core {:mvn/version "2.0.0"}                  ; Bitemporal DB
  org.clojure/clojure {:mvn/version "1.11.4"}            ; Clojure
  org.clojure/clojurescript {:mvn/version "1.11.60"}       ; CLJS
  garden/garden {:mvn/version "1.3.10"}                   ; CSS
  }}
```

### JavaScript Dependencies

```json
{
  "three": "^0.158.0",
  "@types/three": "^0.158.0"
}
```

### Native Dependencies

| Tool | Version | Purpose |
|------|---------|---------|
| Java | JDK 17+ | Clojure runtime |
| Node.js | 18+ | npm, Three.js |
| Clojure CLI | latest | Dependency management |

---

## 🌐 Runtime Stack

### Electric Clojure v3

**What it does**:
- Cross-boundary computation (server ↔ client)
- Differential dataflow (minimal WebSocket messages)
- JIT compilation (no ahead-of-time build needed)
- Hot code reload (changes propagate instantly)

**Key Features Used**:
- `(e/server ...)` - Server-side computation
- `(e/client ...)` - Client-side computation
- `(e/atom ...)` - Cross-boundary reactive state
- `(e/Effect ...)` - Side effects with cleanup
- `(e/div {...} ...)` - Hiccup → DOM rendering

**Architecture**:
```
Server (JVM Clojure) ↔ WebSocket ↔ Client (CLJS/JS)
    ↓                                    ↓
  XTDB                              Browser DOM
    ↓                                    ↓
  Database                          Three.js Canvas
```

### XTDB v2

**Bitemporal Model**:
```
+---------------------+       +---------------------+
|  Valid Time         |       | Transaction Time    |
|  (real-world when)  |       | (when recorded)     |
+---------------------+       +---------------------+
| 2024-01-01 10:00   |       | 2024-01-02 15:30   |
| 2024-01-02 09:00   |       | 2024-01-02 16:00   |
| 2024-01-03 08:00   |       | 2024-01-03 10:00   |
+---------------------+       +---------------------+
           ↓       ↓                       ↓       ↓
      [Fact A]  [Fact B]              [Tx 1]    [Tx 2]
```

**Queries Used**:
```clojure
;; Standard query
(xt/q node '{:find [e] :where [[e :portfolio/item]]})

;; Bitemporal query (AS OF a date)
(xt/q node '{:find [e] :where [[e :portfolio/item]]}
     {:valid-time [vt :in date]})

;; Full bitemporal
(xt/q node '{:find [e] :where [[e :portfolio/item]]}
     {:valid-time [vt :in date] :tx-time [tt :in date]})
```

---

## 🎨 Frontend Stack

### Portfolio Rendering

```clojure
;; Electric Hiccup -> DOM
defn hero-section []
  (e/client
    (e/div {:class "hero"}
      (e/h1 {:class "text-4xl"} "Welcome")
      (e/p {:class "text-gray-400"} "A designer's portfolio"))))
```

### Three.js Integration

```clojure
;; Create Three.js scene
defn threejs-scene []
  (e/client
    (let [container (e/ref nil)]
      (e/Effect
        (fn []
          (let [scene (THREE/Scene.)
                camera (THREE/PerspectiveCamera.)
                renderer (THREE/WebGLRenderer.)]
            ;; Setup scene
            ))
        #())
      (e/div {:ref container}))))
```

### Garden CSS

```clojure
;; Programmatic CSS
defstyles screen
  [:.hero {:background "linear-gradient(135deg, #667eea 0%, #764ba2 100%)"
           :min-height "100vh"
           :display "flex"
           :align-items "center"]]
```

### Tailwind CSS

Optional integration via CDN (configured in `electric.edn`):
```html
<script src="https://cdn.tailwindcss.com"></script>
```

---

## 🗃️ Data Stack

### XTDB Schema

Defined in `xtdb.edn`:

```clojure
{:xtdb
 {:node {:xtdb/mem {:xtdb/index-store {:xtdb/lmdb {:path "data/xtdb"}}}}
  :initial-schema
  [[:add-attribute :portfolio/item]
   [:add-attribute :item/title :string]
   [:add-attribute :item/slug :string]
   [:add-attribute :item/valid-from :instant]
   [:add-attribute :item/transaction-time :instant]
   ;; ... 20+ more attributes
   ]}}
```

**Entities**:
- `:portfolio/item` - Portfolio content items
- `:blog/post` - Blog posts from Sanity
- `:note/id` - Spatial notes
- `:section/id` - Section configurations

### Sanity.io CMS

**Schema**:
```groq
*[_type == "post"]{
  title,
  slug,
  excerpt,
  body,
  publishedAt,
  tags
}
```

**Client**: `portfolio.sanity.client` namespace
```clojure
(defn get-blog-posts []
  (fetch-groq '*[_type == "post"]{title, slug, excerpt, publishedAt}'))
```

---

## ⚡ Compute Stack

### WebAssembly (WASM)

**Supported Languages**:

| Language | Compiler | Status |
|----------|----------|--------|
| **Ada** | GNAT (gnat2wasm) | Experimental |
| **Fortran** | Emscripten (emcc) | Experimental |
| **Rust** | wasm-pack | Production-ready |
| **C/C++** | Emscripten | Production-ready |

**Usage**:
```clojure
;; Load WASM module
defn compute [input]
  (e/client
    (let [module (get-wasm "physics")]
      (.exports module (calculate input))))
```

**Build Process**:
```bash
# Ada
gnat2wasm -o physics.wasm physics.adb

# Fortran  
emcc fortran.f90 -o math.wasm -s MODULARIZE -s EXPORT_ES6
```

---

## 🚀 Deployment Stack

### Containerization

**Dockerfile**: Multi-stage build
```dockerfile
FROM ghcr.io/hyperfiddle/electric:latest AS builder
COPY . .
RUN clojure -Spom -M -m electric.compiler

FROM ghcr.io/hyperfiddle/electric:latest
COPY --from=builder /app/target /target
COPY --from=builder /app/resources /resources
EXPOSE 3000
CMD ["clojure", "-M", "-m", "portfolio.system"]
```

### Hosting Providers

| Provider | Status | URL |
|----------|--------|-----|
| **Railway.app** | Planned | railway.app |
| **Fly.io** | Planned | fly.io |
| **Docker Hub** | Ready | hub.docker.com |
| **GitHub Container Registry** | Ready | ghcr.io |

### Nix Environment

**flake.nix** (WIP):
```nix
{
  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
  };
  
  outputs = { self, nixpkgs }:
    nixpkgs.lib genres.devShells {
      default = pkgs: with pkgs; {
        packages = [
          clojure
          nodejs
          java
          electric-cli
          wasmtime
        ];
      };
    };
}
```

---

## 🔧 Development Tools

### Version Control

- **Git** - Source control
- **GitHub** - Hosting, CI/CD, Issues
- **Conventional Commits** - Commit message standard

### Development Environment

| Tool | Purpose | Configuration |
|------|---------|---------------|
| **Nix** | Reproducible environment | `flake.nix` |
| **Docker** | Containerized dev | `docker-compose.yml` |
| **Clojure CLI** | Dependency management | `deps.edn` |
| **node.js** | JavaScript runtime | `package.json` |
| **Java** | JVM runtime | JDK 17+ |

### Code Quality

| Tool | Purpose | Status |
|------|---------|--------|
| **clj-kondo** | Static analysis | Not yet configured |
| **cljfmt** | Code formatting | Not yet configured |
| **CIDER** | IDE integration | Recommended |
| **Calva** | VS Code Clojure | Recommended |

---

## 📊 Feature Matrix

| Feature | Technology | Status | Priority |
|---------|------------|--------|----------|
| Portfolio sections | Electric + Hiccup | ✅ Working | High |
| Three.js 3D | Three.js + Electric | ✅ Working | High |
| Garden CSS | Garden | ✅ Working | Medium |
| XTDB persistence | XTDB | ✅ Working | High |
| Time travel UI | XTDB bitemporal | ⏳ Planned | High |
| Blog from Sanity | Sanity GROQ | ✅ Client ready | High |
| WASM Ada | GNAT → WASM | ⏳ Planned | Medium |
| WASM Fortran | Emscripten → WASM | ⏳ Planned | Medium |
| Property Inspector | Electric + XTDB | ⏳ Planned | High |
| Spatial Notes | Three.js + XTDB | ⏳ Planned | Medium |
| Live Edit | Electric atoms | ⏳ Planned | Medium |
| Multiplayer | Electric WebSockets | ⏳ Planned | Medium |
| Semantic Zoom | Three.js camera | ⏳ Planned | Low |
| Guest Mode | XTDB + Three.js | ⏳ Planned | Low |
| WebGPU | WebGPU API | ⏳ Experimental | Low |

---

## 🎓 Learning Resources

### Electric Clojure
- [Official Documentation](https://github.com/hyperfiddle/electric)
- [Electric Tutorial](https://github.com/hyperfiddle/electric/tree/master/src/doc)
- [Example Projects](https://github.com/hyperfiddle/electric-starter-app)
- [Discussions](https://github.com/hyperfiddle/electric/discussions)

### XTDB
- [Official Documentation](https://xtdb.com/docs)
- [XTDB GitHub](https://github.com/xtdb/xtdb)
- [Bitemporal Tutorial](https://xtdb.com/docs/tutorials/bitemporal)
- [Datalog Query Guide](https://xtdb.com/docs/reference/datalog-queries)

### Three.js
- [Official Documentation](https://threejs.org/docs/)
- [Examples](https://threejs.org/examples/)
- [ClojureScript Bindings](https://github.com/thheller/threejs.cljs)

### Garden
- [GitHub](https://github.com/noprompt/garden)
- [API Documentation](https://github.com/noprompt/garden/wiki)

### Sanity.io
- [Documentation](https://www.sanity.io/docs)
- [GROQ Query Language](https://www.sanity.io/docs/querying-data/writing-queries)
- [Clojure Client Example](https://github.com/sanity-io/client-examples)

### WASM
- [MDN WebAssembly](https://developer.mozilla.org/en-US/docs/WebAssembly)
- [Emscripten](https://emscripten.org/)
- [WebAssembly.org](https://webassembly.org/)

---

## 💡 Decision Log

### Why Electric over UIx + shadow-cljs?

**Problem**: UIx + shadow-cljs requires manual API calls, state synchronization, and fetch operations. The network boundary is explicit and must be manually managed.

**Solution**: Electric Clojure erases the network boundary. Server-side atoms automatically propagate changes to all connected clients via differential dataflow. No fetch, no useEffect, no manual sync.

**Impact**: 
- 70% less boilerplate code
- Real-time updates without polling
- Server and client written as one system
- Hot code reload across all clients

### Why XTDB over Postgres/Sanity for primary storage?

**Problem**: Standard databases don't track both "when it was true" (valid time) and "when it was recorded" (transaction time). Building history/undo features requires massive custom code.

**Solution**: XTDB's bitemporal model tracks both dimensions natively. Time travel queries are built-in.

**Impact**:
- Native support for "as of" queries
- Automatic history tracking
- Audit trail without custom code
- Undo/redo becomes trivial

**Trade-off**: XTDB for primary storage, Sanity for blog content (CMS features needed)

### Why Three.js over WebGPU (currently)?

**Problem**: WebGPU is cutting-edge but has limited browser support and fewer resources.

**Solution**: Three.js has excellent browser support, mature ecosystem, and works well with Electric.

**Future**: WebGPU will be added as an experimental feature for high-performance rendering, with Three.js as the fallback.

### Why Garden over Tailwind CSS?

**Problem**: Tailwind requires runtime CSS processing or build steps. Garden generates static CSS from Clojure data structures.

**Solution**: Garden CSS is:
- Fully programmatic (Clojure → CSS)
- No runtime overhead
- Composable and reusable
- Works with Electric's server-side rendering

**Trade-off**: Can still use Tailwind via CDN for rapid prototyping

---

## 📋 Dependency Graph

```
portfolio-clojure
├── Electric Clojure v3
│   ├── Clojure 1.11.4
│   └── ClojureScript 1.11.60
├── XTDB v2
│   └── Datalog (built-in)
├── Garden 1.3.10
├── Three.js 0.158.0
├── Sanity.io (external API)
└── WASM modules (external compilation)
    ├── Ada (GNAT compiler)
    └── Fortran (Emscripten)
```

---

## 🎯 Summary

This stack represents a **next-generation web application architecture** that combines:

1. **Full-stack Clojure** - One language, server and client
2. **Differential dataflow** - Minimal network traffic, real-time updates
3. **Bitemporal database** - Time travel as a first-class feature
4. **3D spatial interface** - Beyond flat web pages
5. **High-performance compute** - WASM for Ada/Fortran in browser
6. **Reproducible deployment** - Docker + Nix everywhere

The result: A **Designer's OS** where the distinction between developer and designer, between tool and artifact, between runtime and development, is erased.
