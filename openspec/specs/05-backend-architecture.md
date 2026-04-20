# Specification: Backend Architecture

> **ID**: `05-backend-architecture`
> **Type**: Architecture
> **Status**: Active
> **Author**: @stussysenik
> **Parent Spec**: `00-projectile`
> **Related Specs**: `01-electric-runtime`, `02-xtdb-schema`, `03-frontend-architecture`, `10-deployment`
> **Related Files**: `src/portfolio/xtdb_node.clj`, `src/portfolio/db/queries.cljc`, `src/portfolio/db/seeds.clj`, `src/portfolio/data/public_content.cljc`, `xtdb.edn`

---

## Summary

The active backend for the public portfolio is a local XTDB 1.x node with seeded portfolio content and a thin query layer consumed by Electric sections.

The delivered backend is now:

1. `portfolio.xtdb-node` for node lifecycle and seeding
2. `portfolio.db.seeds` for transforming authored `.cljc` content into XTDB documents
3. `portfolio.db.queries` for section-focused reads and transactions
4. `portfolio.data.public-content` as the canonical authored content source

This is the real runtime backend for the public shell, not a placeholder.

---

## Architecture

```text
+------------------------------------------------------------------+
|                        BACKEND ARCHITECTURE                       |
+------------------------------------------------------------------+
|                                                                  |
|  Authored content                                                 |
|  +-----------------------------+                                  |
|  | data/public_content.cljc    |                                  |
|  | hero, works, talks, cv, ... |                                  |
|  +---------------+-------------+                                  |
|                  |                                                |
|                  v                                                |
|  +-----------------------------+                                  |
|  | db/seeds.clj                |  content -> XTDB docs            |
|  +---------------+-------------+                                  |
|                  | submit-tx                                      |
|                  v                                                |
|  +-----------------------------+                                  |
|  | xtdb_node.clj               |  start, seed, status, stop       |
|  | xtdb.edn -> RocksDB stores  |                                  |
|  +---------------+-------------+                                  |
|                  |                                                |
|                  v                                                |
|  +-----------------------------+                                  |
|  | db/queries.cljc             |  section-oriented read helpers    |
|  +---------------+-------------+                                  |
|                  |                                                |
|                  v                                                |
|  +-----------------------------+                                  |
|  | Electric sections           |  e/server runtime calls          |
|  +-----------------------------+                                  |
+------------------------------------------------------------------+
```

---

## Implementation Details

### 1. Node Lifecycle

`src/portfolio/xtdb_node.clj` owns the singleton XTDB process:

- `init!` starts XTDB from `xtdb.edn`
- `seed!` is invoked during startup
- `status` exposes node state for diagnostics
- `stop!` closes the node cleanly

The node persists locally through RocksDB-backed stores defined in `xtdb.edn`.

### 2. Content Seeding

`src/portfolio/db/seeds.clj` converts authored data into runtime documents.

The seed set includes:

- singleton documents for profile, hero, CV, gifts, OS facts, topology, and system metadata
- ordered documents for works, blog posts, talks, likes, process steps, labs, academia, and gallery items

This keeps the authoring surface simple while still exercising a real database-backed runtime.

### 3. Query Layer

`src/portfolio/db/queries.cljc` is the supported public backend API.

Current responsibilities:

- expose the active XTDB snapshot
- wrap Datalog queries and transactions
- provide section-specific accessors such as `get-hero`, `get-works`, `get-talks`, `get-blog-posts`, `get-labs`, and `get-runtime-summary`

The query namespace is `.cljc` only so the shell can require it from shared namespaces, but the real implementations are on the JVM side.

### 4. Electric Integration

The public shell does not query XTDB directly from the browser.

Instead:

- UI sections call shared helpers
- reads cross the boundary with `e/server`
- XTDB remains a server-side concern

That keeps the browser model simple while still making the delivered shell genuinely data-backed.

---

## Current Constraints

The backend intentionally does not claim:

- authored content mutating through an admin UI
- a remote CMS as the primary source of truth
- full bitemporal inspection tooling in the public shell
- hosted XTDB operations beyond the local production-like path

Those remain follow-on work.

---

## Validation

The backend architecture is healthy when all of the following are true:

- `clojure -M -e "(require '[portfolio.xtdb-node :as node] '[portfolio.db.queries :as db]) (node/init!) (println (db/get-runtime-summary))"` returns a seeded summary
- XTDB reports persistent local stores through `xt/status`
- the entity count includes the seeded public content set
- public sections render via `portfolio.db.queries` instead of directly reading static data structures in the view layer
- browser-level verification can load XTDB-backed routes from the prod-like shell
