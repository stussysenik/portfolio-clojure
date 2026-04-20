# Portfolio Clojure: Electric + XTDB Migration

## 🎯 Overview

This document tracks the migration of `portfolio-clojure` from a **Squint-compiled ClojureScript library** to a **standalone Electric Clojure + XTDB application**.

**Result**: A fully independent Clojure application with no dependency on `portfolio-forever` (Svelte project).

---

## 🗺️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    portfolio-clojure                           │
│  ┌───────────────────────────────────────────────────────┐  │
│  │  Electric Clojure v3 (Cross-boundary runtime)              │  │
│  │  - Server: Clojure JVM                                   │  │
│  │  - Client: ClojureScript → JavaScript                      │  │
│  │  - Transport: WebSockets (differential dataflow)           │  │
│  └───────────────────────────────────────────────────────┘  │
│                                    │                              │
│                                    ▼                              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │  XTDB v2 (Bitemporal Database)                           │  │
│  │  - Valid Time: When fact was true in real world          │  │
│  │  - Transaction Time: When record was written              │  │
│  │  - Enables: Time travel, history scrubbing, undo          │  │
│  └───────────────────────────────────────────────────────┘  │
│                                    │                              │
│       ┌────────────────────┐  ┌────────────────────┐          │
│       │ Three.js            │  │ Garden CSS          │          │
│       │ - 3D Rendering      │  │ - Programmatic CSS  │          │
│       │ - WebGL              │  │ - Tailwind-like     │          │
│       └────────────────────┘  └────────────────────┘          │
│                                    │                              │
│       ┌────────────────────┐  ┌────────────────────┐          │
│       │ WASM Modules        │  │ Sanity CMS          │          │
│       │ - Ada (compile)     │  │ - Blog content      │          │
│       │ - Fortran (compile) │  │ - GROQ queries       │          │
│       └────────────────────┘  └────────────────────┘          │
└─────────────────────────────────────────────────────────────┘
```

---

## 🎲 Migration Phases

### ✅ Phase 1: Foundation (COMPLETED)

**Commit**: `feat/electric-migration`

**Changes**:
- ✅ Removed Squint configuration (`squint.edn`, `package.json`)
- ✅ Added Electric configuration (`deps.edn`, `electric.edn`, `xtdb.edn`)
- ✅ Renamed all 42 `.cljs` files to `.clj` for Electric compatibility
- ✅ Created `portfolio/system.clj` - Electric + XTDB entry point
- ✅ Created `portfolio/db/queries.clj` - XTDB query layer (replaces Convex)
- ✅ Created `portfolio/electric/app.clj` - Main app with routing
- ✅ Created `portfolio/electric/components.clj` - Reusable Electric components
- ✅ Created `portfolio/styles/theme.clj` - Garden CSS definitions
- ✅ Created `portfolio/threejs/scene.clj` - Three.js integration
- ✅ Created `portfolio/sanity/client.clj` - Sanity CMS client
- ✅ Created `portfolio/wasm/loader.clj` - WASM module management
- ✅ Updated `portfolio/data/*.clj` - Static data as Clojure structures
- ✅ Added Dockerfile for containerized deployment
- ✅ Added Nix flake for development environment (in progress)

**Verification**:
```bash
# Start the server
clojure -M -m portfolio.system

# Open browser to http://localhost:3000
```

### 🔄 Phase 2: Component Conversion (NEXT)

**Task**: Convert existing `.clj` files from Squint/JS interop to Electric-compatible code.

**Files to Convert** (42 total, organized by priority):

#### High Priority (Core functionality):
- [ ] `core.clj` - Main initialization and utilities
- [ ] `sections/registry.clj` - Section metadata (already pure data, should work)
- [ ] `sections/index.clj` - Section registry
- [ ] `data/content.clj` - Already converted ✅
- [ ] `data/cv.clj` - Already converted ✅
- [ ] `data/labs.clj` - Already converted ✅
- [ ] `data/layout_config.clj` - Already pure data ✅
- [ ] `data/overrides.clj` - Already pure data ✅

#### Medium Priority (Sections):
- [ ] `sections/hero.clj` - Replace Convex subscriptions with XTDB queries
- [ ] `sections/works.clj` - Replace Convex with XTDB
- [ ] `sections/blog.clj` - Use Sanity client
- [ ] `sections/cv.clj` - Use XTDB data
- [ ] `sections/gallery.clj` - Add Three.js integration
- [ ] `sections/terminal.clj` - Electric-compatible terminal
- [ ] `sections/process.cljs`
- [ ] `sections/os.clj`
- [ ] `sections/labs.clj`
- [ ] `sections/likes.clj`
- [ ] `sections/minor.clj`
- [ ] `sections/gifts.clj`
- [ ] `sections/talks.clj`
- [ ] `sections/ascii.clj`
- [ ] `sections/academia.clj`

#### Medium Priority (Components):
- [ ] `components/donut.clj`
- [ ] `components/works_table.clj`

#### Medium Priority (Stores):
- [ ] `stores/controls.clj`
- [ ] `stores/site_mode.clj`
- [ ] `stores/toast.clj`
- [ ] `stores/admin_drafts.clj`
- [ ] `stores/admin_view.clj`
- [ ] `stores/staged_flags.clj`

#### Low Priority (Convex replacement):
- [ ] `convex/client.clj` - Replace with XTDB

#### Low Priority (Admin/Command OS):
- [ ] `admin/*.clj` - Admin features
- [ ] `command_os/*.clj` - Command system

### 🚀 Phase 3: Advanced Features

**New functionality to add** (not in original Squint version):

- [ ] **Time Slider**: Bitemporal XTDB queries for portfolio history
- [ ] **Property Inspector**: Smalltalk-style object inspection
- [ ] **Spatial Notes**: 3D annotation system with XTDB persistence
- [ ] **Live Edit**: Click-to-edit any element (saves to XTDB)
- [ ] **Multiplayer**: Real-time collaboration via Electric
- [ ] **Semantic Zoom**: Raskin-style continuous zoom interface
- [ ] **Guest Mode**: Visitor notes pinned to 3D coordinates

### 🌐 Phase 4: Deployment

**Targets**:
- [ ] Railway.app (primary)
- [ ] Fly.io (secondary)
- [ ] Docker Compose (local dev)
- [ ] Nix flake (dev environment)

**Files**:
- ✅ Dockerfile
- [ ] railway.json
- [ ] fly.toml
- [ ] flake.nix
- [ ] docker-compose.yml

---

## 📊 File Structure

```
portfolio-clojure/
├── .git/
├── .gitignore
├── Dockerfile
├── bin/
│   └── build                     # Build script
├── deps.edn                     # Clojure dependencies
├── electric.edn                 # Electric compiler config
├── xtdb.edn                     # XTDB schema
├── railway.json                 # Railway deployment
├── fly.toml                     # Fly.io deployment
├── flake.nix                    # Nix development environment
├── resources/
│   └── public/                  # Static assets
│       └── garden.css           # Generated CSS
├── src/
│   └── portfolio/
│       ├── system.clj           # Entry point
│       ├── electric/
│       │   ├── app.clj          # Main app
│       │   └── components.clj   # Reusable components
│       ├── db/
│       │   └── queries.clj      # XTDB queries
│       ├── data/
│       │   ├── content.clj      # Portfolio content
│       │   ├── cv.clj            # CV data
│       │   ├── labs.clj          # Lab projects
│       │   ├── layout_config.clj # Layout settings
│       │   └── overrides.clj      # Runtime overrides
│       ├── styles/
│       │   └── theme.clj         # Garden CSS
│       ├── threejs/
│       │   └── scene.clj         # Three.js integration
│       ├── sanity/
│       │   └── client.clj        # Sanity CMS
│       ├── wasm/
│       │   └── loader.clj        # WASM management
│       ├── admin/                # Admin features (42 .clj files)
│       ├── command_os/           # Command system
│       ├── components/           # UI components
│       ├── convex/               # Legacy Convex (to replace)
│       ├── sections/             # Portfolio sections
│       └── stores/               # State management
└── wasm/
    ├── ada/                      # Ada source
    ├── fortran/                  # Fortran source
    └── build.edn                 # WASM build config
```

---

## 🔧 Key Differences: Squint vs Electric

| Aspect | Squint | Electric |
|--------|--------|----------|
| **Purpose** | CLJS → MJS compiler for JS interop | Full-stack Clojure runtime (server + client) |
| **Compilation** | AOT to ES Modules | JIT compilation, differential sync |
| **State** | Imports .mjs into JS/TS | Cross-boundary atoms, server pushes to clients |
| ** communication** | None (static) | WebSockets with differential dataflow |
| **Data** | External (Convex, Sanity) | Built-in XTDB + external APIs |
| **UI** | Returns JS objects | Returns Hiccup, Electric renders to DOM |
| **Dependencies** | Node.js, npm | JVM, Clojure deps |

**Migration Strategy**: 
1. Keep data structures (they're already Clojure)
2. Replace `js*` interop with Electric Hiccup
3. Replace `(defn ... #js {...})` with `(e/div {...} ...)`
4. Replace Convex subscriptions with XTDB queries
5. Wrap browser-side code in `(e/client ...)`
6. Wrap server-side code in `(e/server ...)`

---

## 🧪 Testing

### Local Development

```bash
# Prerequisites (via Nix flake or manual install):
# - Clojure CLI
# - Java (JDK 17+)
# - Node.js (for Three.js)

# Install deps
clojure -Spom

# Start Electric server
clojure -M -m portfolio.system

# Access at http://localhost:3000
```

### XTDB console

```bash
# Start standalone XTDB for debugging
java -jar xtdb-http-server.jar --config xtdb.edn

# In REPL:
(require '[portfolio.system :as sys])
(def node (sys/get-node))
(xt/q node '{:find [?e] :where [[?e :portfolio/item]]})
```

---

## 📦 Deployment

### Railway.app

```bash
# Install railway CLI
npm install -g @railway/cli

# Deploy
railway init
railway up

# Environment variables:
# - PORT=3000
# - SANITY_TOKEN=your_token
```

### Fly.io

```bash
# Install flyctl
curl -L https://fly.io/install.sh | sh

# Deploy
fly launch
fly deploy
fly scale count 2

# Environment variables:
fly secrets set SANITY_TOKEN=your_token
```

### Docker Compose (local)

```yaml
# docker-compose.yml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "3000:3000"
    volumes:
      - xtdb-data:/data/xtdb
    environment:
      - SANITY_TOKEN=${SANITY_TOKEN}
volumes:
  xtdb-data:
```

---

## 🎯 Next Steps

1. **Merge `feat/electric-migration` to main**
2. **Phase 2**: Convert high-priority .clj files to Electric
3. **Verify**: Test all sections render correctly
4. **Phase 3**: Add advanced features (Time Slider, Inspector, etc.)
5. **Phase 4**: Deploy to Railway/Fly.io
6. **Phase 5**: Add WASM (Ada + Fortran) compilation

---

## 📚 Resources

- [Electric Clojure Documentation](https://github.com/hyperfiddle/electric)
- [XTDB Documentation](https://xtdb.com/docs)
- [Garden CSS](https://github.com/noprompt/garden)
- [Three.js](https://threejs.org/)
- [Sanity.io](https://www.sanity.io/)

---

## 💡 Design Philosophy

This portfolio embodies several key principles:

1. **Everything is an Object** (Smalltalk): All UI elements can be inspected and edited
2. **Erase the Network**: Electric makes server/client feel like one machine
3. **Time Travel**: XTDB's bitemporal model enables historical exploration
4. **Malleability**: The system is designed to be modified while running
5. **Spatial Programming**: 3D space as a programming environment

The ultimate vision: A **Designer's OS** where the distinction between designer and developer, between tool and artifact, between runtime and development, is erased.
