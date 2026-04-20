# Frontend Architecture Specification

> **ID**: `03-frontend-architecture`
> **Type**: Subspec
> **Parent**: `00-projectile`
> **Status**: Active
> **Version**: 1.2.0
> **Created**: 2024-04-20
> **Owners**: @stussysenik
> **Related Specs**: `01-electric-runtime`, `04-migration-plan`, `08-garden-css`, `10-deployment`
> **Related Files**: `src/portfolio/main.cljc`, `src/portfolio/ui/`, `src/portfolio/data/public_content.cljc`, `src-dev/dev.cljc`, `src-prod/prod.cljc`, `src/portfolio/db/queries.cljc`, `src/portfolio/xtdb_node.clj`

---

## Summary

The active frontend is now an **XTDB-backed Electric shell** built around:

- a single Electric entrypoint in `src/portfolio/main.cljc`
- a route-driven shell in `src/portfolio/ui/os_shell.cljc`
- section components in `src/portfolio/ui/sections/*.cljc`
- public content seeded from `src/portfolio/data/public_content.cljc`
- XTDB queries exposed through `src/portfolio/db/queries.cljc`

This is the **working public path** for the portfolio. The public app currently prioritizes:

1. reliable local boot
2. readable public content
3. distinctive shell/navigation
4. deployable Electric runtime behavior
5. one honest backend story

The deeper system architecture is still larger than the current public shell, but the following are now real in the baseline:

- XTDB-backed section queries
- local RocksDB persistence
- Tailwind + Garden styling working together
- a UIx sidecar mounted beside the Electric shell

The older `src/portfolio/electric/*` path still exists in the repository, but it is no longer the primary frontend architecture.

Earlier Astro migration work has been removed from the active repo boundary. The current architecture is single-track:

1. Electric is the public runtime
2. XTDB is the active backend
3. localhost on port `8080` is the primary feedback loop

---

## Architecture

```
+------------------------------------------------------------------+
|                    PUBLIC FRONTEND ARCHITECTURE                  |
+------------------------------------------------------------------+
|                                                                  |
|  Browser                                                         |
|    |                                                             |
|    v                                                             |
|  +---------------------+       WebSocket / Electric runtime      |
|  | portfolio.main      |<-----------------------------------+    |
|  | Main / electric-boot|                                    |    |
|  +----------+----------+                                    |    |
|             |                                               |    |
|             v                                               |    |
|  +---------------------+                                    |    |
|  | ui/os_shell.cljc    |                                    |    |
|  | header / nav / main |                                    |    |
|  | footer / overlays   |                                    |    |
|  +----------+----------+                                    |    |
|             |                                               |    |
|   +---------+-------------------------------------------+   |    |
|   |         |          |         |         |            |   |    |
|   v         v          v         v         v            v   |    |
| hero     works      talks      cv       blog       other sections |
| sections rendered from ui/sections/*.cljc                     |    |
|                                                               |    |
|  +---------------------+                                      |    |
|  | public_content.cljc |                                      |    |
|  | EDN-like Clojure    |                                      |    |
|  | data namespaces     |                                      |    |
|  +---------------------+                                      |    |
|                                                               |    |
|  +---------------------+                                      |    |
|  | theme/font toggles  |                                      |    |
|  | local atoms +       |                                      |    |
|  | localStorage        |                                      |    |
|  +---------------------+                                      |    |
|                                                               |    |
|  Server                                                       |
|    |                                                          |
|    v                                                          |
|  +---------------------+                                      |
|  | src-dev/dev.cljc    |  local dev boot                      |
|  | src-prod/prod.cljc  |  prod-like local boot                |
|  +---------------------+                                      |
|                                                               |
|  Deferred infrastructure                                      |
|  +---------------------+                                      |
|  | xtdb_node.clj       |  live XTDB boot + seed path          |
|  | legacy electric/*   |  not active public path              |
|  +---------------------+                                      |
+------------------------------------------------------------------+
```

---

## Active File Topology

```
src/
├── portfolio/
│   ├── main.cljc                    # Active Electric entrypoint
│   ├── data/
│   │   └── public_content.cljc      # Public portfolio content
│   ├── ui/
│   │   ├── os_shell.cljc            # Active application shell
│   │   ├── command_palette.cljc     # Keyboard-driven navigation layer
│   │   ├── inspector.cljc           # Current inspector overlay/view
│   │   ├── theme_switcher.cljc      # Theme toggle + persistence
│   │   ├── font_switcher.cljc       # Font toggle + persistence
│   │   └── sections/
│   │       ├── hero.cljc
│   │       ├── works.cljc
│   │       ├── talks.cljc
│   │       ├── cv.cljc
│   │       ├── blog.cljc
│   │       ├── likes.cljc
│   │       ├── gifts.cljc
│   │       ├── process.cljc
│   │       ├── gallery.cljc
│   │       ├── terminal.cljc
│   │       ├── academia.cljc
│   │       ├── os.cljc
│   │       ├── labs.cljc
│   │       └── ascii.cljc
│   ├── electric/                    # Legacy migration track
│   └── xtdb_node.clj                # XTDB bootstrap + seed path
│
├── src-dev/
│   └── dev.cljc                     # Canonical local development boot
└── src-prod/
    └── prod.cljc                    # Canonical prod-like local boot
```

## Routing Model

### Current Routing

Routing is **hash-based** and handled in `portfolio.ui.os-shell`.

The shell reads `window.location.hash`, normalizes the result to a keyword, and stores it in a local atom watched by Electric.

```clojure
(defn read-location-route []
  #?(:cljs (let [hash (some-> js/window .-location .-hash (str/replace #"^#" ""))]
             (keyword (if (str/blank? hash) "home" hash)))
     :clj :home))
```

### Active Route Table

| Route | Section |
|------|---------|
| `#home` | Hero + works overview |
| `#works` | Works |
| `#talks` | Talks |
| `#cv` | CV |
| `#blog` | Blog |
| `#likes` | Likes |
| `#gifts` | Gifts |
| `#process` | Process |
| `#gallery` | Gallery |
| `#terminal` | Terminal |
| `#academia` | Academia |
| `#os` | OS |
| `#labs` | Labs |
| `#topology` | ASCII / topology |
| `#inspector` | Inspector |

### Routing Constraints

- Hash routing is acceptable for the current localhost and portfolio-launch scope.
- Nested content routes such as blog slugs are deferred until the public shell is fully stabilized.
- The active route table should stay aligned with the visible nav; hidden or half-wired routes should not remain in the primary shell.

---

## Data Model

### Public Content Source

`src/portfolio/data/public_content.cljc` is the current public content source for:

- profile identity
- hero copy and calls to action
- works archive
- blog post summaries
- talks
- CV
- likes
- gifts
- process steps
- labs
- academia
- OS facts and topology copy

This remains intentionally simple at the authoring layer. The authored content still lives in `.cljc`, but the active public shell now reads that content through XTDB after boot-time seeding.

### Current Rule

For the public shell:

- treat `.cljc` content namespaces as the authoring source of truth
- seed the authored content into XTDB at runtime boot
- render public sections through XTDB-backed query helpers

---

## State Management

### Active State

The current frontend uses small, explicit atoms for UI state:

- current page
- current theme
- current font
- current inspected object

Theme and font controls persist to `localStorage` and mirror onto document-level `data-theme` and `data-font` attributes.

```clojure
(reset! !current-theme next)
(.setItem js/localStorage "portfolio-theme" next)
(.setAttribute js/document.body.parentElement "data-theme" next)
```

### Deferred State

These are not part of the launch-critical frontend baseline:

- server-backed session state
- XTDB query-driven state
- bitemporal filters
- collaborative or multi-user state
- admin drafting/staging state

## Runtime Split

| Runtime | Port | Role | Status |
|------|------|------|------|
| Electric dev/prod-like shell | `8080` | Current honest baseline | Active |

### Rule

Documentation must distinguish:

- what is currently shipping
- what is still deferred

---

## Shell Responsibilities

`portfolio.ui.os-shell/OsShell` owns the public shell contract:

- site header and nav
- section selection
- footer/status bar
- theme and font toggles
- command palette mount
- inspector overlay mount

This shell should remain honest about system state. If a capability is deferred, the UI should say so directly instead of implying production-ready infrastructure that is still stubbed.

Example: `BITEMPORAL: DEFERRED` is a correct public-shell status string for the current architecture.

---

## Local Boot Paths

The frontend architecture now assumes two canonical local commands:

### Development

```bash
clojure -M:dev -m dev
```

Responsibilities:

- start the Shadow compiler
- watch the Electric frontend
- serve `portfolio/index.dev.html`
- mount the Electric websocket adapter

### Prod-like Local Verification

```bash
clojure -M:prod -m prod
```

Responsibilities:

- serve `portfolio/index.prod.html`
- mount the Electric websocket adapter
- exercise the production entry path without enabling the full research stack

---

## Legacy and Deferred Tracks

### Legacy

The following code is no longer the authoritative public frontend path:

- `src/portfolio/electric/*`
- older `src/portfolio/sections/*.clj` migration-era code
- the static verification shell in `resources/public/index.html`

These may remain in the repo temporarily, but they should not define the active frontend architecture.

### Deferred

The following capabilities are tracked separately from the current shell:

- bitemporal timeline tooling
- richer inspector behavior
- Three.js-integrated public surfaces
- remote authoring or CMS-backed content flow
- WASM-backed labs features

---

## Validation

The frontend architecture is considered healthy when:

- `clojure -M:prod -e "(require 'prod) (println :prod-ok)"` succeeds
- the public shell renders from `portfolio.main`
- all primary hash routes return non-empty content
- theme/font controls remain functional
- XTDB-backed content is available through the section query layer

Example verification sources for this architecture:

- OpenSpec validation via `./openspec/validate.sh`
- route sweeps over all public hash routes
- manual localhost verification at `http://localhost:8080`

---

## Acceptance Criteria

- [ ] `src/portfolio/main.cljc` remains the active Electric entrypoint
- [ ] `src/portfolio/ui/os_shell.cljc` remains the only primary public shell
- [ ] all public routes render from `src/portfolio/ui/sections/*`
- [ ] public content comes from `src/portfolio/data/public_content.cljc`
- [ ] localhost boot is documented via `src-dev/dev.cljc` and `src-prod/prod.cljc`
- [ ] legacy `src/portfolio/electric/*` is treated as non-primary architecture
- [ ] deferred infrastructure is identified explicitly rather than implied

---

## Related

- `openspec/changes/004-content-first-launch.md`
- `openspec/changes/005-localhost-first-baseline.md`
- `src/portfolio/main.cljc`
- `src/portfolio/ui/os_shell.cljc`
- `src/portfolio/data/public_content.cljc`
