# Change: Functional Portfolio Baseline

> **ID**: `009`
> **Type**: Change
> **Status**: Superseded
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `03-frontend-architecture`, `09-sanity-integration`, `10-deployment`

---

## Summary

This change documented a temporary **Astro-first functional baseline** decision that has since been superseded by the Electric-only homecoming track.

It is kept only as historical change context.

At the time, the plan was to deliver a functional portfolio baseline first so the project could be used for real applications before deeper Electric features became a dependency.

The baseline is:

- Astro in `frontend/` as the public application surface
- `bin/frontend-prod` as the production-like local command
- local/private deployment only
- strong content, routing, and responsive behavior before advanced runtime ideas
- Electric kept in the repo as the experimental and future-upgrade track

This change exists to convert the current repo from "multiple promising directions" into one executable delivery sequence.

---

## Why This Change Exists

The repository now has two truths:

1. the **Astro frontend** already builds and runs cleanly as a production-shaped app
2. the **Electric runtime** is still strategically valuable, but it is not yet the safe baseline for shipping the functional portfolio

Trying to finish both at once keeps the project interesting, but not finished.

The immediate goal is simpler:

- finish the portfolio people can actually browse
- make deployment repeatable
- keep Electric available for the second pass where it can add differentiated behavior

---

## Decision

For the functional launch window:

1. **Astro is the public baseline**
2. **Electric is the retained experimental/runtime track**
3. **Private deployment only** is in scope; public release mechanics are not

### In Scope

- `frontend/src/pages/index.astro` as the current public page shell
- `frontend/src/lib/fallback-content.ts` and Sanity loading as the content path
- `bin/frontend-prod` as the production-like local runtime
- navigation, section completeness, responsiveness, and contactability
- one deployment target with one smoke-tested path

### Explicitly Out of Scope

- making Electric the release baseline right now
- public package/release workflows
- advanced Electric-only ideas as launch blockers
- deep platform features such as inspector semantics, time travel, multiplayer, or spatial runtime work

---

## Delivery Phases

### Phase 0: Boundary Cleanup

Goal: remove ambiguity about what ships first.

1. Update OpenSpec and README to state that Astro is the functional launch path
2. Remove or de-emphasize release/publication language that does not apply to this private project workflow
3. Create a clean local git boundary for deployment/runtime changes only

### Phase 1: Functional Portfolio Surfaces

Goal: complete the portfolio someone can actually review.

1. Finalize hero and identity block
2. Finalize selected work cards and outbound links
3. Finalize writing previews
4. Add or complete about/CV, talks/process, and contact sections
5. Ensure all sections support a clear application-ready narrative

### Phase 2: Product Hardening

Goal: make the site feel finished instead of merely present.

1. Improve navigation and section jump behavior
2. Tighten mobile and desktop layout consistency
3. Verify metadata, favicon, and social-preview basics
4. Reduce obvious bundle or asset problems that affect the public baseline

### Phase 3: Private Deployment

Goal: make the portfolio shareable through one repeatable path.

1. Pick one host only
2. Verify the production command and environment contract
3. Run one end-to-end smoke test against the deployment-shaped runtime
4. Document the exact deploy path in repo-local terms

### Phase 4: Electric Return Track

Goal: resume the differentiated system work after the baseline is live.

1. Decide which Electric feature actually improves the shipped portfolio first
2. Port only one or two high-value capabilities into the baseline
3. Keep the Electric track additive until its prod runtime is proven stable

---

## Definition of Done

The functional baseline is complete when all of the following are true:

- [ ] `npm run build:frontend` succeeds from a clean checkout
- [ ] `./bin/frontend-prod` is the documented production-like local check
- [ ] the homepage contains complete hero, work, writing, about/CV, and contact/application paths
- [ ] desktop and mobile layouts both feel intentional and coherent
- [ ] one private deployment path is documented and repeatable
- [ ] Electric remains available in-repo without blocking the shipped portfolio

---

## Recommended Execution Order

If work starts immediately, the next passes should happen in this order:

1. lock the boundary: docs, commands, and clean local commit
2. finish the missing portfolio sections
3. polish responsiveness and visual consistency
4. wire the single deployment path
5. return to Electric for differentiated features

---

## Estimated Effort

With focused scope:

- Phase 0: `0.5 day`
- Phase 1: `1-2 days`
- Phase 2: `0.5-1 day`
- Phase 3: `0.5-1 day`

Total expected effort to a credible functional baseline: **~2-4 focused days**

---

## Related

- `openspec/changes/004-content-first-launch.md`
- `openspec/changes/006-astro-sanity-preview-track.md`
- `openspec/changes/008-production-runtime-hardening.md`
- `frontend/src/pages/index.astro`
- `bin/frontend-prod`
