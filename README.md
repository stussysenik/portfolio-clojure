# Portfolio Clojure

> **A Designer's OS** - A living portfolio exploring the intersection of design, code, and spatial computing.

[![Electric Clojure](https://img.shields.io/badge/Electric_Clojure-v3-blue)](https://github.com/hyperfiddle/electric)
[![XTDB](https://img.shields.io/badge/XTDB-v2-purple)](https://xtdb.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](https://opensource.org/licenses/MIT)
[![GitHub](https://img.shields.io/badge/GitHub-stussysenik/portfolio--clojure-black)](https://github.com/stussysenik/portfolio-clojure)

---

## 🎯 What is this?

This is a **standalone Clojure application** built with:
- **Electric Clojure v3** - Cross-boundary runtime (server + client)
- **XTDB v2** - Bitemporal database for time-travel capabilities
- **Three.js** - 3D rendering and spatial interfaces
- **Garden** - Programmatic CSS generation from Clojure
- **Sanity.io** - Headless CMS for blog content
- **WASM** - Ada and Fortran computation in the browser

**This is NOT a Squint library for Svelte anymore.** This is a complete, independent Electric Clojure application.

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│  Electric Clojure v3                                               │
│  ┌─────────────────┐    ┌─────────────────┐                   │
│  │   Server        │◄──►│    Client       │                   │
│  │  (JVM Clojure)  │    │ (CLJS/JS)       │                   │
│  │                 │    │                 │                   │
│  └────────┬────────┘    └────────┬────────┘                   │
│           │                       │                              │
│           ▼                       ▼                              │
│  ┌─────────────────┐    ┌─────────────────┐                   │
│  │    XTDB v2      │    │  Three.js 3D    │                   │
│  │  (Bitemporal)   │    │  (WebGL)        │                   │
│  └─────────────────┘    └─────────────────┘                   │
│           │                       │                              │
│           ▼                       ▼                              │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                    Features                                 │    │
│  │  ✓ Time Travel UI      ✓ Property Inspector                │    │
│  │  ✓ Spatial Notes       ✓ Live Edit Mode                    │    │
│  │  ✓ Multiplayer         ✓ Semantic Zoom                   │    │
│  │  ✓ WASM Compute        ✓ Blog from Sanity                 │    │
│  └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
```

---

## ⚡ Quick Start

### Prerequisites

- **Java** (JDK 17+) - Clojure runtime
- **Node.js** (18+) - For Three.js
- **Clojure CLI** - Dependency management

**Recommended**: Use [Nix](#nix-development) for reproducible environment

### Installation

```bash
# Clone the repository
git clone https://github.com/stussysenik/portfolio-clojure.git
cd portfolio-clojure

# Install dependencies
clojure -Spom

# Start the server
clojure -M -m portfolio.system
```

**Access**: Open http://localhost:3000 in your browser

---

## 📚 Documentation

| Document | Purpose |
|----------|---------|
| **[PROGRESS.md](PROGRESS.md)** | Track development progress and migration status |
| **[TECHSTACK.md](TECHSTACK.md)** | Complete technology stack documentation |
| **[MIGRATION.md](MIGRATION.md)** | Detailed migration plan from Squint to Electric |

---

## 🌱 Project Structure

```
portfolio-clojure/
├── README.md                    # This file
├── PROGRESS.md                  # Development progress tracking
├── TECHSTACK.md                 # Technology stack documentation
├── MIGRATION.md                 # Migration plan
├── 
├── deps.edn                     # Clojure dependencies
├── electric.edn                 # Electric compiler configuration
├── xtdb.edn                     # XTDB database schema
├── Dockerfile                   # Container deployment
├── .gitignore                   # Git ignore patterns
├── 
├── bin/
│   └── build                   # Build script
├── 
├── src/
│   └── portfolio/
│       ├── system.clj          # Electric + XTDB entry point
│       ├── db/
│       │   └── queries.clj     # XTDB query layer
│       ├── electric/
│       │   ├── app.clj         # Main application with routing
│       │   └── components.clj  # Reusable Electric components
│       ├── data/
│       │   ├── content.clj     # Portfolio content data
│       │   ├── cv.clj           # CV/Resume data
│       │   ├── labs.clj         # Lab projects data
│       │   ├── layout_config.clj # Layout configurations
│       │   └── overrides.clj     # Runtime overrides
│       ├── styles/
│       │   └── theme.clj       # Garden CSS definitions
│       ├── threejs/
│       │   └── scene.clj       # Three.js integration
│       ├── sanity/
│       │   └── client.clj      # Sanity CMS client
│       ├── wasm/
│       │   └── loader.clj      # WASM module management
│       ├── admin/              # Admin features (legacy from Squint)
│       ├── command_os/         # Command system (legacy)
│       ├── components/         # UI components
│       ├── convex/             # Convex client (to be replaced)
│       ├── sections/           # Portfolio sections
│       └── stores/             # State management
│
├── resources/
│   └── public/                # Static assets
│
├── wasm/                      # WASM source files
│   ├── ada/                   # Ada source code
│   └── fortran/              # Fortran source code
│
└── docker-compose.yml         # Local development
```

---

## 🚀 Features

### ✅ Implemented (Phase 1)

- **Electric Clojure Runtime** - Full-stack Clojure with cross-boundary computation
- **XTDB Database** - Bitemporal persistence layer with schema
- **Hash-based Routing** - Client-side navigation (/ , /lab, /inspector)
- **Three.js Integration** - 3D scene with spinning cube (demo)
- **Garden CSS** - Programmatic CSS generation
- **Sanity CMS Client** - Ready for blog integration
- **WASM Loader** - Framework for loading WASM modules

### 🔄 In Development (Phase 2)

- **Portfolio Sections** - Converting all sections from Squint to Electric
- **Component Library** - Reusable UI components
- **LiveEdit Mode** - Click-to-edit any element

### ⏳ Planned (Phase 3)

- **Time Slider** - Scrub through portfolio history using XTDB's bitemporal queries
- **Property Inspector** - Smalltalk-style object inspector (right-click any element)
- **Spatial Notes** - 3D annotations pinned to coordinates, persisted to XTDB
- **Multiplayer Collaboration** - Real-time collaboration via Electric WebSockets
- **Semantic Zoom** - Continuous zoom interface (Raskin's "Humane Interface")
- **Guest Mode** - Visitors can leave notes in the 3D space

### 💡 Future (Phase 4+)

- **WebGPU Integration** - High-performance rendering alternative
- **WASM Ada** - Compile Ada to WebAssembly for numerical computing
- **WASM Fortran** - Compile Fortran to WebAssembly for scientific computing
- **AI Integration** - LLMs for content generation and analysis
- **Offline Support** - Local-first architecture with synchronization

---

## 🛠️ Development

### Nix Development (Recommended)

Use Nix for a fully reproducible development environment:

```bash
# Enter development shell (requires Nix installed)
nix develop

# This provides:
# - Clojure CLI
# - Java JDK 17+
# - Node.js 18+
# - Electric CLI
# - WASM tools
```

Then run:
```bash
clojure -Spom -M -m portfolio.system
```

### Manual Setup

Without Nix, install these manually:

```bash
# Java
brew install openjdk@17

# Node.js
brew install node@18

# Clojure CLI
brew install clojure

# Install dependencies
clojure -Spom

# Install Three.js
npm install three @types/three
```

### Build

```bash
# Manual build
./bin/build

# Or individually:
clojure -Spom -M -m electric.compiler
```

---

## 🌐 Deployment

### Docker (Recommended)

```bash
# Build image
docker build -t portfolio-clojure .

# Run locally
docker run -p 3000:3000 portfolio-clojure

# Deploy to Railway
railway up

# Deploy to Fly.io
fly deploy
```

### Environment Variables

| Variable | Purpose | Required |
|----------|---------|----------|
| `PORT` | Server port | No (default: 3000) |
| `SANITY_TOKEN` | Sanity.io API token | No (blog won't work) |
| `XTDB_PATH` | XTDB data directory | No (default: data/xtdb) |

---

## 📊 Migration Status

This project was migrated from **Squint-compiled ClojureScript library** to **standalone Electric Clojure application**.

### Before (Squint Era)
```
portfolio-forever (Svelte) → imports → portfolio-clojure (Squint → .mjs)
```

### After (Electric Era)
```
portfolio-clojure (Electric + XTDB) → standalone web app
```

**No dependency on portfolio-forever anymore!** This is a fully independent application.

### Migration Progress

- ✅ **Phase 0**: Repository setup
- ✅ **Phase 1**: Electric foundation (42 .cljs → .clj files renamed, new infrastructure)
- 🔄 **Phase 2**: Component conversion (37 files to convert)
- ⏳ **Phase 3**: Advanced features
- ⏳ **Phase 4**: Deployment polish

See **[PROGRESS.md](PROGRESS.md)** for detailed tracking.

---

## 🤝 Contributing

We welcome contributions! See **[PROGRESS.md](PROGRESS.md)** for ways to help.

### Quick Contribution Guide

1. **Fork** the repository
2. **Pick a task** from Phase 2 list in PROGRESS.md
3. **Create a branch**
4. **Make changes**
5. **Test locally**
6. **Submit a Pull Request**

### Conversion Guidelines

When converting files from Squint to Electric:

**Before:**
```clojure
(defn get-data []
  (js* "import { api } from '$lib/app-shims'"
    (.onUpdate client (aget api "cv" "getVisibleCV") #js {} identity)))

defn component []
  #js {:title "Hello" :content "World"})
```

**After:**
```clojure
(ns my.component
  (:require [electric.compiler :as e]
            [portfolio.db.queries :as db]))
(set! *electric* true)

defn get-data []
  (e/server (db/get-cv-data)))

defn component []
  (e/client
    (let [data (e/atom nil)]
      (e/Effect (fn [] (e/server (reset! data (get-data))) #()))
      (e/div {:class "component"}
        (e/h1 (:title @data))
        (e/p (:content @data)))))
```

---

## 📜 License

MIT © [stussysenik](https://github.com/stussysenik)

---

## 🙏 Acknowledgments

- **[Electric Clojure](https://github.com/hyperfiddle/electric)** - The revolutionary runtime
- **[XTDB](https://xtdb.com)** - The bitemporal database
- **[Three.js](https://threejs.org)** - The 3D library
- **[Sanity.io](https://www.sanity.io)** - The headless CMS
- **[Garden](https://github.com/noprompt/garden)** - Programmatic CSS

---

## 🎯 Vision

This portfolio is more than a website - it's a **Designer's OS**, a living system that embodies several key principles:

1. **Everything is an Object** (Smalltalk philosophy) - All UI elements can be inspected and modified
2. **Erase the Network** (Electric) - Server and client feel like one machine
3. **Time Travel** (XTDB) - Explore the portfolio's history like a version control system
4. **Malleability** - The system is designed to be modified while running
5. **Spatial Programming** - 3D space as a first-class programming environment
6. **Multiplayer by Default** - Real-time collaboration built-in

The ultimate goal: A system where the distinction between **designer** and **developer**, between **tool** and **artifact**, between **runtime** and **development**, is erased.
