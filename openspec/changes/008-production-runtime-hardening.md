# Change: Production Runtime Hardening

> **ID**: `008`
> **Type**: Change
> **Status**: Active
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `00-index`, `01-electric-runtime`, `03-frontend-architecture`, `05-backend-architecture`, `10-deployment`

---

## Summary

Harden the delivered Electric stack so it is practical to run and release as the production baseline.

This change adds:

- runtime port resolution for `dev` and `prod`
- reuse of an already-running project shadow-cljs instance during `./bin/dev`
- normalized deployment and backend OpenSpec docs
- explicit semantic-release documentation for local release operation

---

## Why This Change Exists

The stack was coherent after `007`, but two operational problems remained:

1. local boot still failed too easily when `8080` or the project shadow-cljs server was already in use
2. parts of OpenSpec still described older backend and deployment shapes instead of the delivered runtime

That left the codebase buildable, but still awkward to use as an everyday production baseline.

---

## Delivered Behavior

After this change:

- `dev` and `prod` honor `PORT`, `PORTFOLIO_PORT`, and `--port`
- occupied application ports auto-shift to the next available local port
- `dev` reuses an existing project shadow-cljs process instead of crashing on the 9630 collision case
- deployment docs describe the actual local production path and semantic-release flow

---

## Validation

This change is complete when all of the following are true:

- [x] `clojure -M:dev -m dev --port 8090` compiles with the new port resolver
- [x] `clojure -M:prod -m prod --port 8091` compiles with the new port resolver
- [x] `./openspec/validate.sh` succeeds against the updated spec set
- [x] `npm run release:check` succeeds with the current semantic-release config
- [x] OpenSpec describes the real deployment/runtime story instead of the older Docker-first placeholder

---

## Follow-On Work

The next deployment milestone is externalization, not more local churn:

- decide whether to ship a container path
- add CI only after the local release path stays stable
- promote either Electric or Astro as the public default when that decision is real
