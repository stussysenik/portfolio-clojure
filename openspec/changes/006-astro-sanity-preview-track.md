# Change: Astro + Sanity Preview Track

> **ID**: `006`
> **Type**: Change
> **Status**: Superseded
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `03-frontend-architecture`, `09-sanity-integration`, `10-deployment`

---

## Summary

This change documented the now-removed **Astro migration workspace** that briefly existed beside the active Electric shell.

It is kept only as historical change context.

At the time, the repo was moving toward:

- Astro as the public content delivery layer
- Tailwind CSS as the styling pipeline for the new frontend
- Nanostores for small client-side shell state
- Sanity Studio with Presentation Tool and visual editing

This is a parallel migration track, not a silent frontend swap. The Electric shell on `localhost:8080` remains the honest baseline while Astro and Studio are wired up on their own local ports.

---

## Decision

The repository now supports two frontend tracks at once:

1. **Electric baseline**
   - `src/portfolio/main.cljc`
   - `src/portfolio/ui/*`
   - localhost verification on `http://localhost:8080`
2. **Astro preview track**
   - `frontend/`
   - `studio/`
   - Astro dev on `http://localhost:4321`
   - Sanity Studio on `http://localhost:3333`

The Astro track is allowed to reuse the existing `.cljc` content model as fallback data until Sanity content is complete.

---

## Scope

### In Scope

- root npm workspaces for `frontend` and `studio`
- Astro server output with Tailwind CSS
- Nanostores-managed theme state
- Sanity-aware data loading with fallback content
- draft-mode enable/disable routes for preview sessions
- Studio schema for site settings, projects, and posts
- Presentation Tool wiring for visual editing

### Out of Scope

- deleting the Electric runtime
- full route parity with the old hash shell
- XTDB revival as part of preview work
- complex authenticated case-study gating
- production hosting choice for Astro/Studio

---

## Local Workflow

### Electric Baseline

```bash
./bin/dev
```

### Astro Frontend

```bash
npm run dev:frontend
```

### Sanity Studio

```bash
npm run dev:studio
```

### Required Environment

Copy `.env.example` and provide:

- Sanity project id
- Sanity dataset
- viewer read token for draft preview

Without those values, the Astro app should still render fallback content, but live preview is intentionally disabled.

---

## Success Criteria

- [x] Astro frontend exists as a workspace
- [x] Tailwind CSS is active in the Astro app
- [x] Nanostores manages at least one shell-level UI state
- [x] Sanity Presentation Tool can target Astro draft-mode routes
- [x] Astro can fall back to local content when Sanity is not configured
- [ ] Astro replaces Electric as the public default runtime
