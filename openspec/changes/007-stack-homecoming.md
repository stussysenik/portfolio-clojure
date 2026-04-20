# Change: Stack Homecoming

> **ID**: `007`
> **Type**: Change
> **Status**: Active
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `00-index`, `01-electric-runtime`, `03-frontend-architecture`, `05-backend-architecture`, `08-garden-css`, `10-deployment`

---

## Summary

Finish the active localhost stack so the repository has one delivered story instead of several partial ones.

This change lands:

- Electric Clojure as the active shell runtime
- XTDB 1.x on RocksDB as a real local database
- seeded content flowing from `public_content.cljc` into XTDB at boot
- Tailwind + Garden as the combined styling pipeline
- a small UIx sidecar mounted by the CLJS boot path
- updated docs describing the delivered architecture honestly

---

## Why This Change Exists

The repo had already converged around one public Electric shell, but three things were still off:

1. the public sections read directly from `.cljc` data instead of a live backend
2. Garden existed in docs more than in the actual runtime
3. OpenSpec still mixed legacy architecture, deferred features, and current behavior

That left the codebase runnable but not coherent.

---

## Delivered Architecture

The active stack is now:

1. `src/portfolio/main.cljc`
2. `src/portfolio/ui/*`
3. `src/portfolio/xtdb_node.clj`
4. `src/portfolio/db/seeds.clj`
5. `src/portfolio/db/queries.cljc`
6. `src/styles/main.css` + `src/portfolio/styles/theme.clj`
7. `src/portfolio/ui/uix_runtime.cljs` + `uix_sidecar.cljs`

The important boundary is:

- `.cljc` content remains the source of truth for authored portfolio data
- XTDB becomes the runtime store for the active Electric shell
- sections fetch via `e/server` from XTDB-backed query helpers

---

## Scope

### In Scope

- XTDB boot from `xtdb.edn`
- content seeding on initialization
- query-backed sections for hero, works, talks, blog, CV, likes, gifts, process, labs, academia, gallery, OS, and inspector
- Garden output written to `resources/public/garden.css`
- production build path via `shadow-cljs release prod`
- updated README and OpenSpec

### Intentionally Not Claimed Here

- full Sanity replacement of the local content seed
- complete Three.js or WASM productization
- deployment automation beyond a working local build path

---

## Validation

This change is complete when all of the following are true:

- [x] `clojure -M -m portfolio.styles.theme` writes `resources/public/garden.css`
- [x] XTDB starts and returns a runtime summary from seeded data
- [x] `shadow-cljs --force-spawn release prod` completes successfully
- [x] `./bin/build` completes successfully
- [x] the served HTML references both Tailwind output and Garden output
- [x] OpenSpec describes the delivered stack instead of the previous mixed state

---

## Follow-On Work

The next milestone is not “make the architecture more ambitious.” It is:

- polish the shipped shell
- deploy it cleanly
- decide whether Astro or Electric becomes the public default later

Only after that should the repo reopen the larger research platform track.
