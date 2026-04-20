# Change: Content-First Launch for Job Applications

> **ID**: `004`
> **Type**: Change
> **Status**: Active
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `00-projectile`, `01-electric-runtime`, `03-frontend-architecture`, `04-migration-plan`, `08-garden-css`, `10-deployment`

---

## Summary

Re-scope `portfolio-clojure` around a **content-first launch** so the Electric/Clojure portfolio becomes ready for job applications as soon as possible.

The guiding principle is:

- **ship a credible, polished portfolio shell first**
- **unlock content authoring second**
- **defer research-grade features until after applications are live**

---

## Why This Change Exists

The current roadmap mixes three very different kinds of work:

1. **Portfolio essentials** — shell, routes, content, responsive UI, deployability
2. **Platform migration** — Electric runtime, store migration, asset migration
3. **Research features** — bitemporal history, inspector, live scratchpad, spatial notes, multiplayer

That scope is too broad for the immediate goal of applying to jobs.

The portfolio does not need the full research stack to be valuable. It needs:

- a stable boot path
- strong typography and layout
- working routes
- finished content sections
- deployable output

---

## Release Definition

### Launch Candidate (what "ready" means)

The Clojure portfolio is considered ready for applications when all of the following are true:

- the app boots reliably from a clean checkout
- core public routes render without placeholder errors
- works, CV, talks, process, labs, and contact/application-relevant content are polished
- mobile and desktop navigation work
- theme and font controls are optional polish, not blockers
- deployment is repeatable

### Explicitly Deferred

These are valuable, but they are **not launch blockers**:

- bitemporal time slider
- Smalltalk inspector
- live scratchpad
- guest mode
- multiplayer collaboration
- semantic zoom
- spatial notes
- admin staging UI
- Ada/Fortran WASM integrations beyond a minimal Labs placeholder

---

## Work Remaining

### Track 1: Runtime and Tooling (P0)

Goal: one honest, repeatable boot path.

1. Finish Electric dependency alignment
2. Resolve Shadow/Closure/dev build conflicts
3. Verify `shadow-cljs compile :dev`
4. Verify the server entrypoint used by the app shell
5. Add a single documented command for local startup

### Track 2: Application Shell (P0)

Goal: portfolio navigation and page structure feel production-ready.

1. Stabilize the main OS shell
2. Verify route-to-section mapping for core pages
3. Remove broken or half-wired UI paths from the primary nav
4. Keep footer/status UI, but reduce anything misleading

### Track 3: Content Surfaces (P0)

Goal: the portfolio becomes application-ready.

1. Finalize Hero
2. Finalize Works
3. Finalize CV
4. Finalize Talks
5. Finalize Process
6. Finalize Labs with a minimal honest scope
7. Ensure one obvious contact / availability path exists

### Track 4: Deployability (P1)

Goal: the portfolio can be shared confidently.

1. Restore a production build path
2. Verify static assets and favicon loading
3. Add one deployment target only
4. Add one smoke test for the public shell

### Track 5: Advanced System Features (P2)

Goal: continue the deeper Designer's OS vision after launch.

This track starts only after the application portfolio is live.

---

## Principal Recommendation

Treat the project as two releases:

### Release A: Portfolio for Hiring

A polished, deployable Electric portfolio with strong content and a distinctive shell.

### Release B: Designer's OS Research Platform

The same codebase extended with time travel, inspector tooling, live malleability, and other experimental interfaces.

This preserves ambition without allowing it to block the hiring outcome.

---

## Estimated Remaining Effort

Assuming focused execution and ruthless scope control:

- **P0 runtime + shell stabilization**: 3-5 working days
- **P0 content integration and polish**: 4-7 working days
- **P1 deployment and verification**: 1-2 working days

### Total to a credible application-ready launch

**~2 weeks of disciplined work**

This estimate assumes:

- no new major feature expansion
- content decisions happen quickly
- advanced Clojure-only features are deferred

---

## Acceptance Criteria

- [ ] Dev compile succeeds
- [ ] One local start command works from a clean checkout
- [ ] Core public routes render cleanly
- [ ] Works, CV, Talks, Process, and Labs are content-ready
- [ ] Site is visually coherent on desktop and mobile
- [ ] One deployment target is working
- [ ] Advanced system features are tracked separately and do not block launch

---

## Related

- `openspec/changes/003-visual-superset.md`
- `openspec/specs/03-frontend-architecture.md`
- `openspec/specs/10-deployment.md`
- `PROGRESS.md`
