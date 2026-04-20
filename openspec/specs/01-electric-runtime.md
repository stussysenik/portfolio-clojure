# Electric Runtime Specification

> **ID**: `01-electric-runtime`
> **Type**: Subspec
> **Parent**: `00-projectile`
> **Status**: Active
> **Version**: 1.1.0
> **Created**: 2024-04-20
> **Owners**: @stussysenik
> **Related Specs**: `03-frontend-architecture`, `05-backend-architecture`, `10-deployment`
> **Related Files**: `electric.edn`, `package.json`, `src/portfolio/main.cljc`, `src-dev/dev.cljc`, `src-prod/prod.cljc`, `src/portfolio/ui/uix_runtime.cljs`, `src/portfolio/ui/uix_sidecar.cljs`, `tests/browser-smoke.cjs`

---

## Summary

Electric Clojure v3 is the active runtime boundary for the public portfolio shell.

The current runtime is defined by:

- `src/portfolio/main.cljc` as the Electric entrypoint
- `src-dev/dev.cljc` as the localhost development boot path
- `src-prod/prod.cljc` as the prod-like local boot path
- `src/portfolio/ui/*` as the rendered shell and section layer
- XTDB-backed server queries executed through `e/server`
- a small UIx sidecar mounted in the client runtime

This is no longer a speculative runtime description. It is the shape the repository actually boots today.

---

## Architecture

```text
+------------------------------------------------------------------+
|                         ELECTRIC RUNTIME                          |
+------------------------------------------------------------------+
|                                                                  |
|  Browser                                                         |
|    |                                                             |
|    v                                                             |
|  +---------------------+                                         |
|  | portfolio/main.cljc |  boot-client                            |
|  | Main / electric-boot|-----------------------------------+     |
|  +----------+----------+                                   |     |
|             |                                              |     |
|             v                                              |     |
|  +---------------------+                                   |     |
|  | ui/os_shell.cljc    |  sections + overlays              |     |
|  +----------+----------+                                   |     |
|             |                                              |     |
|             v                                              |     |
|  +---------------------+                                   |     |
|  | UIx sidecar mount   |  client-only React surface        |     |
|  +---------------------+                                   |     |
|                                                            |     |
|                       Electric WebSocket                    |     |
|                                                            |     |
|  +---------------------+                                   |     |
|  | src-dev/dev.cljc    |  dev boot + shadow watch reuse    |     |
|  | src-prod/prod.cljc  |  prod boot + static release       |     |
|  +----------+----------+                                   |     |
|             |                                              |     |
|             v                                              |     |
|  +---------------------+                                   |     |
|  | XTDB query helpers  |  db/queries.cljc via e/server     |     |
|  +---------------------+                                   |     |
+------------------------------------------------------------------+
```

---

## Configuration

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
     [:link {:rel "stylesheet" :href "/css/main.css"}]
     [:link {:rel "stylesheet" :href "/garden.css"}]]
    [:body
     {:class "bg-gray-900 text-white font-sans"}
     "%s"]]]
  :garden
  {:output-to "resources/public/garden.css"}}}
```

### Boot Entrypoints

The runtime has two supported JVM entrypoints:

- `clojure -M:dev -m dev`
- `clojure -M:prod -m prod`

The corresponding shell scripts are:

- `./bin/dev`
- `./bin/prod`

`dev` starts XTDB, boots Jetty, and attempts to start the project shadow-cljs watcher. If a shadow-cljs server for the same project is already running, the runtime now reuses it instead of failing.

`prod` assumes styles and the production client bundle have been built, then serves `resources/public/portfolio/index.prod.html` plus the Electric websocket endpoint.

The UIx sidecar also relies on the npm-side React runtime declared in `package.json`:

- `react`
- `react-dom`

### Port Handling

The runtime now supports:

- `PORT`
- `PORTFOLIO_PORT`
- `--port <n>`

If the requested port is occupied, `dev` and `prod` will select the next available local port instead of crashing immediately.

---

## Active Runtime Contract

### Server Boundary

The Electric shell delegates runtime reads through `e/server` into `portfolio.db.queries`.

```clojure
(defn electric-boot [ring-request]
  #?(:clj  (e/boot-server {} Main (e/server ring-request))
     :cljs (e/boot-client {} Main (e/server (e/amb)))))
```

### Client Boundary

The browser boot mounts two things:

1. the Electric app itself
2. the UIx sidecar mount

That keeps the public shell Electric-first while still allowing a small React-based companion surface where it is useful.

---

## Deferred Work

This runtime spec intentionally does not claim:

- a fully containerized production runtime
- CDN asset distribution
- complete Three.js/WASM runtime integration
- Sanity as the default public content source

Those tracks remain in the repository, but they are not part of the current runtime baseline.

---

## Validation

The Electric runtime is healthy when all of the following are true:

- `./bin/dev` starts even when a project shadow-cljs instance already exists
- `./bin/prod` serves the production HTML shell and websocket endpoint
- `./bin/build` completes a production shadow-cljs release
- `npm run verify:browser` confirms the prod-like shell and UIx sidecar render in Chromium
- the served HTML references both `/portfolio/css/main.css` and `/garden.css`
- XTDB-backed sections still render through the Electric shell
