# Change: Localhost-First Electric Baseline

> **ID**: `005`
> **Type**: Change
> **Status**: Active
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `01-electric-runtime`, `03-frontend-architecture`, `04-migration-plan`, `10-deployment`

---

## Summary

Establish a **single honest localhost baseline** for the portfolio so development can move quickly without being blocked by deferred platform work.

The baseline is:

- Electric shell running locally on `localhost:8080`
- active app path rooted in `src/portfolio/main.cljc`
- public content sourced from `src/portfolio/data/public_content.cljc`
- XTDB explicitly deferred instead of half-wired
- one documented dev path and one prod-like local verification path

This change exists to convert the project from an architecture migration into a shippable local product loop.

---

## Why This Change Exists

The repo has already crossed an important threshold:

- the public Electric shell mounts
- the core routes render
- the app can be verified locally

The remaining risk is no longer "can Electric render at all?" It is now:

1. too many competing boot paths
2. stale docs pointing at old architecture
3. deferred infrastructure still leaking into the public story
4. scope drift back into XTDB and research features before localhost is stable

Without a localhost-first baseline, the project stays technically interesting but operationally fuzzy.

---

## Decision

For the next release window, the portfolio is defined as a **content-first Electric application**, not a complete Designer's OS platform.

### In Scope

- `src/portfolio/main.cljc` as the only active frontend entrypoint
- `src-dev/dev.cljc` as the canonical local development command
- `src-prod/prod.cljc` as the canonical prod-like local verification command
- `src/portfolio/ui/*` as the active frontend implementation
- `src/portfolio/data/public_content.cljc` as the public content source
- route completeness, visual coherence, and localhost reliability

### Explicitly Out of Scope

- real XTDB boot and bitemporal queries
- Sanity integration for launch
- Three.js as a launch blocker
- WASM as a launch blocker
- admin tooling
- advanced inspector semantics
- multiplayer or shared dynamic state

---

## Target Local Workflow

### Development Loop

```bash
clojure -M:dev -m dev
```

Expected outcome:

- server boots on `localhost:8080`
- Electric shell loads
- hash routes can be exercised manually
- section edits show up in the active frontend path

### Prod-like Verification

```bash
clojure -M:prod -m prod
```

Expected outcome:

- production entry HTML is served
- Electric websocket mount works
- route smoke tests can run against the same active app shell

---

## Required Cleanup

### P0 Documentation Cleanup

1. Update OpenSpec to point to the real frontend path
2. Update README to document the real localhost commands
3. Mark the older `src/portfolio/electric/*` track as legacy

### P0 Workflow Cleanup

1. Add simple wrapper commands such as `bin/dev` and `bin/prod`
2. Ensure one default port and one documented URL
3. Remove stale references to the temporary static verification shell from the normal workflow

### P0 Product Cleanup

1. Keep only routes that return meaningful content
2. Make footer/status strings match actual system state
3. Keep private/protected work as a thin layer above the public shell, not a new platform

---

## Architecture Impact

### Before

- frontend ownership split between `main.cljc`, `ui/*`, `electric/*`, and older migration files
- docs still framed the app as if XTDB and deeper platform features were already integral
- localhost behavior existed but was not the clearly defined milestone

### After

- one active frontend path
- one active localhost story
- deferred infrastructure separated from launch scope
- future platform work can resume after the public shell is stable

---

## Success Criteria

This change is complete when all of the following are true:

- [x] `clojure -M:dev -m dev` is the documented default startup path
- [x] `clojure -M:prod -m prod` is the documented prod-like local check
- [x] `src/portfolio/main.cljc` is the unambiguous active entrypoint
- [x] `src/portfolio/ui/*` is documented as the active frontend
- [x] stale public verification pages are no longer part of the main workflow
- [x] XTDB is described as deferred, not silently assumed
- [x] the route shell is stable enough that localhost becomes the default feedback loop

---

## Estimated Effort

For the current repo state, this is a short stabilization track:

- documentation and command cleanup: `1-2 hours`
- boot-path cleanup and wrapper scripts: `1-2 hours`
- localhost smoke verification and route sanity pass: `1-2 hours`

Total expected effort: **half a day**

---

## Follow-On Work

Once this baseline is complete, the next sensible milestone is:

### Release A

A portfolio-ready public shell with:

- stable localhost workflow
- polished core sections
- one simple deployment target
- optional lightweight private-case-study gating

Only after that should the deeper Designer's OS platform work resume.

---

## Related

- `openspec/changes/004-content-first-launch.md`
- `openspec/specs/03-frontend-architecture.md`
- `src/portfolio/main.cljc`
- `src-dev/dev.cljc`
- `src-prod/prod.cljc`
