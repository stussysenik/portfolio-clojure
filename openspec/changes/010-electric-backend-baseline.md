# Change: Electric Backend Baseline

> **ID**: `010`
> **Type**: Change
> **Status**: Active
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `02-xtdb-schema`, `03-frontend-architecture`, `05-backend-architecture`, `10-deployment`

---

## Summary

Standardize the portfolio backend around a **local XTDB-backed Electric runtime** and stop treating external services or migration tracks as the primary database story.

The backend baseline is:

- Electric Clojure as the application runtime
- XTDB 1.x on local RocksDB as the portfolio database
- `.cljc` content in `src/portfolio/data/public_content.cljc` as the authored source
- boot-time seeding through `src/portfolio/db/seeds.clj`
- section-focused reads through `src/portfolio/db/queries.cljc`

This replaces the previous ambiguity between local authored data, Astro/Sanity migration work, and older platform ideas such as Convex.

---

## Decision

For the functional portfolio baseline:

1. **XTDB is the only real database**
2. **Electric is the only public application runtime**
3. **Convex is not part of the active stack**
4. **Sanity is not the launch database**

The repo already contains the core backend shape needed to do this honestly. The missing work is normalization and phased expansion, not another backend rewrite.

---

## Why XTDB Fits This Repo

XTDB matches the project for three reasons:

1. it already exists in the codebase and is wired into dev/prod boot
2. it keeps the authored data local and queryable without introducing a second platform dependency
3. it leaves room for future time-aware and history-aware features without forcing them into the launch scope

For the immediate portfolio, XTDB should be used first as a **stable content database**, not as a research excuse.

---

## Functional Baseline

### Source of Truth

Author portfolio content in:

- `src/portfolio/data/public_content.cljc`

Seed that content into XTDB at boot via:

- `src/portfolio/db/seeds.clj`

Read it in the Electric UI through:

- `src/portfolio/db/queries.cljc`

Boot the node through:

- `src/portfolio/xtdb_node.clj`
- `src-dev/dev.cljc`
- `src-prod/prod.cljc`

### Runtime Rule

For launch:

- authored content remains easy to edit in Clojure data
- the running app reads through XTDB query helpers
- the browser never talks to XTDB directly
- Electric crosses the boundary with `e/server`

This keeps the public shell simple while ensuring the app is genuinely data-backed.

---

## Phased Plan

### Phase 1: Read-Only Portfolio Database

Goal: make the current database story complete and boring.

1. keep profile, hero, works, talks, blog, CV, likes, process, labs, academia, and topology in seeded XTDB docs
2. ensure all public sections read through `portfolio.db.queries`
3. verify `./bin/dev` and `./bin/prod` both initialize XTDB and render from it
4. remove docs and runtime language that suggest Sanity, Astro, or Convex are active dependencies

### Phase 2: Local Private Authoring Layer

Goal: support iteration without changing the public backend story.

1. add draft or notes documents inside XTDB for private-only content
2. keep private case studies or work-in-progress material queryable but not surfaced by default
3. expose small internal toggles or filtered queries instead of introducing a separate remote backend

### Phase 3: Time-Aware Features

Goal: use XTDB for something distinctive after the baseline is stable.

1. add valid-time history for selected entities only
2. expose one clear feature such as portfolio timeline, revisions, or project history
3. keep bitemporal features additive rather than forcing them into every section

---

## Data Boundaries

The public portfolio needs only a small set of document kinds right now:

- singleton docs: profile, hero, CV, gifts, OS facts, topology, system metadata
- ordered collections: works, blog posts, talks, likes, process steps, labs, academia, gallery items
- optional private docs later: drafts, notes, protected case-study metadata

Everything else is deferred until the shipped portfolio actually needs it.

---

## Validation

This change is complete when all of the following are true:

- [ ] `portfolio.xtdb-node/init!` starts from a clean checkout
- [ ] `portfolio.db.seeds/seed!` populates the public content set without manual setup
- [ ] `portfolio.db.queries/get-runtime-summary` reports meaningful seeded counts
- [ ] core Electric sections render through XTDB-backed reads
- [ ] Convex is no longer described as part of the active runtime story
- [ ] external CMS or migration tracks are no longer treated as the launch database

---

## Recommended Next Steps

1. keep XTDB and Electric as the baseline and remove the Astro migration path separately
2. tighten the query layer so every visible section uses the same backend pattern
3. add one small private-data concept in XTDB only after the public sections are finished
4. defer real bitemporal UI until the functional portfolio is already solid

---

## Related

- `src/portfolio/xtdb_node.clj`
- `src/portfolio/db/seeds.clj`
- `src/portfolio/db/queries.cljc`
- `src/portfolio/data/public_content.cljc`
- `xtdb.edn`
