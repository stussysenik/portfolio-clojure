# Change: Live Demo Portfolio Backbone

> **ID**: `012`
> **Type**: Change
> **Status**: Active
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `03-frontend-architecture`, `05-backend-architecture`, `10-deployment`

---

## Summary

Unify the active Electric portfolio around a stronger public proof surface:

- an editorial, lighter-weight visual shell inspired by the strongest `portfolio-forever` references
- a works experience where each project can expose both an external link and a real embedded demo
- a content/data contract that treats deployments, previews, and embeds as first-class portfolio assets
- a repeatable path for live clickable demos instead of static outbound-only listings

The urgent user-facing target is the works surface, but the architectural goal is broader: the portfolio should feel like a place where software can be inspected, touched, and configured, not only described.

---

## Why This Change Exists

The current Electric portfolio proves that the stack boots and renders, but it does not yet present the work in the strongest way.

Three issues are blocking that:

1. the public shell is visually weaker than the strongest prior `portfolio-forever` deployments
2. the works section behaves more like a generic archive than a living product surface
3. deployed demos are not modeled cleanly enough to support both preview and direct interaction inside the portfolio

This change exists to make the public portfolio more honest:

- when a work is live, the site should link to it clearly
- when a work is embeddable, the site should let the visitor try it immediately
- when a work has multiple deployment states, the data model should describe them explicitly

---

## Decision

The active Electric portfolio will gain a **live-demo backbone** centered on the works experience.

### Core Product Decision

For portfolio works:

1. every work may expose an **external canonical URL**
2. every work may expose a **preview/deployment URL**
3. every work may expose an **embed URL** when it is safe and useful to render in-frame
4. the UI should distinguish those states rather than collapsing them into a single generic link

### UX Decision

The portfolio should move closer to an editorial product index:

- denser rows instead of generic cards as the default work presentation
- stronger hierarchy and less ornamental chrome
- live preview/detail rail for the selected work
- clear actions such as `visit`, `preview`, and `open live demo`

### Content Decision

`clean-writer.mxzou.com` is the first explicit anchor example for the embed-capable path.

That means the content model must support:

- canonical deployed URL
- embeddable runtime URL
- optional preview/deployment URL
- optional notes about whether the demo is interactive, read-only, or blocked from embedding

---

## Preserve / Extract Ledger

The implementation for `012` should not drift by taste alone. The user asked for a tracked menu of preserved winners, so this change now uses simple decision math plus explicit check state.

### Decision Math

`priority score = user pull (1-5) + distinctiveness (1-5) + extraction leverage (1-5)`

- `user pull`: how strongly the user identified the pattern as a winner
- `distinctiveness`: how much the pattern makes the portfolio feel like this portfolio instead of a generic shell
- `extraction leverage`: how efficiently the pattern can strengthen the active Electric implementation

### Winner Ledger

| Component | User Pull | Distinctiveness | Extraction Leverage | Score | Preserve | Extract in `012` | Current Status | Notes |
|-----------|-----------|-----------------|---------------------|-------|----------|------------------|----------------|-------|
| Navigation stacks | 5 | 4 | 4 | 13/15 | [x] | [x] | applied in shell | Keep the stacked menu feel and route-highlight rhythm rather than flattening navigation into a single generic strip. |
| Colored works table | 5 | 5 | 5 | 15/15 | [x] | [x] | applied in works | This is the main winner for the public proof surface: dense rows, color coding, and now proof-state tracking. |
| Process page structure | 4 | 4 | 4 | 12/15 | [x] | [x] | partial extraction | Reuse the explicit checklist/step framing in the works rail so decisions and readiness stay inspectable. |
| CV stack discipline | 4 | 4 | 5 | 13/15 | [x] | [x] | partial extraction | Reuse stacked metadata rows and label/value rhythm in the selected-work rail. |

### Implementation Checklist

- [x] preserve the navigation stack pattern as an intentional shell choice
- [x] preserve and expand the colored works table instead of replacing it with generic cards
- [x] add a numeric/checkable proof state for works so completeness can be tracked
- [x] reuse process/CV structural patterns inside the new works detail rail
- [ ] extract the same winner-ledger method into future shell-wide redesign decisions

---

## Scope

### In Scope

- redesign the public works surface around denser editorial presentation
- add content fields for canonical links, preview links, and embed links
- extend XTDB seed/query flow to carry the new work metadata
- support a live embedded demo rail when a work allows framing
- support a clear external launch path when a work should open in its own tab
- use the strongest existing `portfolio-forever` deployments as visual reference inputs

### Out of Scope

- rebuilding the full public shell in Astro again
- introducing a remote CMS before the new work model is proven locally
- porting every external project into the repo immediately
- Mux-backed media infrastructure in the first pass
- generalized multi-work sandbox orchestration beyond what the works page needs first

Mux may still become part of the longer-term backbone, but it is not required to land the first rigorous pass of interactive portfolio demos.

---

## Reference Inputs

The design and behavior direction for this change should be excavated from:

- the strongest `portfolio-forever` Vercel deployments supplied by the user
- the current Electric local build
- the best surviving patterns from the earlier portfolio surfaces:
  - sparse editorial layout
  - stronger identity block
  - colorful, legible works table
  - live miniature/demo thinking rather than passive thumbnails

The purpose is not visual cloning. The purpose is to preserve the strongest interaction and presentation ideas while re-grounding them in the Electric stack.

---

## Architecture

```text
+------------------------------------------------------------------+
|                  LIVE DEMO PORTFOLIO BACKBONE                    |
+------------------------------------------------------------------+
|                                                                  |
|  Authored work content                                            |
|  +------------------------------+                                 |
|  | public_content.cljc          |                                 |
|  | title, copy, links, embed    |                                 |
|  +---------------+--------------+                                 |
|                  |                                                |
|                  v                                                |
|  +------------------------------+                                 |
|  | db/seeds.clj                 |  work metadata -> XTDB docs     |
|  +---------------+--------------+                                 |
|                  |                                                |
|                  v                                                |
|  +------------------------------+                                 |
|  | db/queries.cljc              |  works + profile + runtime data |
|  +---------------+--------------+                                 |
|                  |                                                |
|                  v                                                |
|  +------------------------------+                                 |
|  | ui/sections/works.cljc       |                                 |
|  | editorial list + preview rail|                                 |
|  +------+-----------------------+                                 |
|         |                                                         |
|         +--> external launch URL                                 |
|         +--> preview/deployment URL                              |
|         +--> embedded iframe demo when supported                 |
|                                                                  |
+------------------------------------------------------------------+
```

---

## Execution Plan

### Phase 1: Formalize the Work Surface Contract

Goal: make demo/deployment state explicit in authored content and runtime documents.

1. extend work entries in `src/portfolio/data/public_content.cljc`
2. support first-class fields for:
   - canonical URL
   - preview URL
   - embed URL
   - embed mode or availability flag
3. ensure `src/portfolio/db/seeds.clj` persists these fields into XTDB documents
4. ensure `src/portfolio/db/queries.cljc` exposes the work data without view-level reconstruction hacks

### Phase 2: Rebuild the Works Experience

Goal: replace the current generic presentation with a denser editorial proof surface.

1. redesign `src/portfolio/ui/sections/works.cljc`
2. prioritize list density, scanability, and stronger visual hierarchy
3. add an active-work detail rail for:
   - summary copy
   - metadata
   - direct launch actions
4. preserve the best colorful indexing cues from the stronger legacy design

### Phase 3: Add Embedded Demo Behavior

Goal: let selected works be touched, not just linked.

1. render an iframe or equivalent embedded surface when `embed-url` is present
2. define fallback behavior when embedding is unavailable
3. make the distinction between:
   - embedded live demo
   - external launch
   - preview deployment
4. start with `clean-writer.mxzou.com` as the first explicit embeddable case

### Phase 4: Normalize Deployment Language

Goal: stop treating deployments as incidental URLs.

1. document which URL is canonical and which is preview-only
2. keep deployment-backed demo links consistent with Vercel reality
3. ensure the public shell can present live-demo links without manual ad hoc edits in the view layer

---

## Acceptance Criteria

- [ ] at least one work supports both external launch and in-portfolio live demo interaction
- [ ] the works page no longer defaults to generic card-grid presentation
- [ ] work entries can describe canonical, preview, and embed URL states explicitly
- [ ] XTDB seed and query flow preserve the new work metadata end-to-end
- [ ] the visual direction is recognizably stronger and closer to the best `portfolio-forever` references
- [ ] `clean-writer.mxzou.com` is either embedded successfully or explicitly represented as a first-class external/live-demo case
- [ ] deployment-backed links are presented as meaningful portfolio actions rather than raw miscellaneous URLs

---

## Risks

### Product Risk

Embedding weak or broken demos will make the portfolio feel less trustworthy than a clean outbound link.

### Technical Risk

Some external deployments may reject framing or degrade badly inside an iframe. The UI must degrade cleanly when embedding fails or is intentionally disabled.

### Scope Risk

Trying to solve full media infrastructure, every historical work, and every shell route at once will dilute the first pass. The correct first milestone is a strong works backbone that can expand later.

---

## Validation

This change should be treated as healthy when all of the following are true:

- the OpenSpec change is accepted as the implementation contract
- the authored content includes explicit live-demo metadata for selected works
- the prod-like Electric shell renders the new works experience without regressions
- at least one embeddable deployment works inside the portfolio surface
- browser-level verification confirms that external and embedded demo actions behave as intended

---

## Related

- `openspec/specs/03-frontend-architecture.md`
- `openspec/specs/05-backend-architecture.md`
- `openspec/specs/10-deployment.md`
- `src/portfolio/data/public_content.cljc`
- `src/portfolio/db/seeds.clj`
- `src/portfolio/db/queries.cljc`
- `src/portfolio/ui/sections/works.cljc`
