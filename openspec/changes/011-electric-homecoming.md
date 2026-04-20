# Change: Electric Homecoming

> **ID**: `011`
> **Type**: Change
> **Status**: Active
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `01-electric-runtime`, `02-xtdb-schema`, `03-frontend-architecture`, `05-backend-architecture`, `10-deployment`

---

## Summary

Remove the Astro and Studio migration track and restore the repository to a **single honest runtime story**:

- Electric Clojure as the public application runtime
- XTDB as the only active database
- UIx as the sidecar React surface
- Garden + Tailwind as the styling pipeline
- shadow-cljs as the active client build tool

This change exists to bring the portfolio back home to the stack that actually defines the project.

---

## Decision

The repository will no longer carry a second frontend track.

For the active project:

1. `src/portfolio/*` is the only frontend/backend application path
2. `src-dev/dev.cljc` and `src-prod/prod.cljc` are the only supported local runtime entrypoints
3. `frontend/` and `studio/` are removed
4. Astro, Sanity preview, and Studio-specific tooling are removed from the active workflow

---

## Why This Change Exists

The Astro migration track created three kinds of confusion:

1. runtime confusion about what actually ships
2. workflow confusion about which commands matter
3. architectural confusion about whether the project is still primarily Electric

That ambiguity is not useful anymore.

The project goal is now explicit:

- finish the portfolio inside this repo
- keep the database and runtime local and understandable
- build outward from Electric and XTDB instead of sideways into another frontend platform

---

## Scope

### In Scope

- remove `frontend/` and `studio/`
- remove Astro-specific scripts, workspace configuration, and build references
- remove `bin/frontend-prod`
- update Docker, README, and OpenSpec to describe the Electric stack only
- keep XTDB, UIx, Garden, Tailwind, and shadow-cljs as the active stack

### Out of Scope

- changing the core Electric application architecture
- replacing XTDB with another database
- introducing a new CMS or authoring platform

---

## Execution Plan

### Phase 1: Remove the Migration Track

1. delete `frontend/`
2. delete `studio/`
3. delete Astro-only support files such as `.env.example` when they only exist for that track
4. remove root npm workspaces and Astro/Studio scripts

### Phase 2: Normalize the Runtime Boundary

1. keep `./bin/dev`, `./bin/prod`, and `./bin/build` as the only public commands
2. remove `./bin/frontend-prod`
3. update Docker to point at the Electric runtime instead of the removed Node server
4. update ignore rules to match the remaining build outputs

### Phase 3: Normalize the Documentation

1. make README describe only the Electric + XTDB + UIx + Garden stack
2. remove Astro/Studio references from active OpenSpec navigation
3. describe Sanity and Astro as removed/deferred rather than active

---

## Acceptance Criteria

- [ ] no root workflow points to `frontend/` or `studio/`
- [ ] `package.json` has no Astro/Studio workspace scripts
- [ ] `./bin/dev`, `./bin/prod`, and `./bin/build` remain the documented commands
- [ ] README describes a single Electric runtime story
- [ ] OpenSpec validates after the cleanup
- [ ] XTDB still boots and returns seeded content through the query layer

---

## Related

- `openspec/changes/010-electric-backend-baseline.md`
- `src/portfolio/main.cljc`
- `src/portfolio/xtdb_node.clj`
- `src/portfolio/db/queries.cljc`
- `bin/dev`
- `bin/prod`
