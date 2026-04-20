# Designer's OS Portfolio - OpenSpec Index

> **ID**: `00-index`
> **Type**: Index
> **Status**: Active
> **Author**: @stussysenik
> **Version**: 1.3.0
> **Created**: 2024-04-20

---

## Summary

This is the **root index** for the Designer's OS Portfolio OpenSpec documentation suite. It provides the entry point to the current Electric portfolio architecture, its supporting infrastructure, and the historical tracks still preserved for reference.

The portfolio is currently an **Electric Clojure portfolio shell with a live XTDB backend**, while the broader Designer's OS platform remains tracked in the same OpenSpec set.

Today the active public architecture is centered on:

1. **Electric public shell** - `src/portfolio/main.cljc` and `src/portfolio/ui/*`
2. **XTDB-backed content runtime** - `.cljc` content is seeded into XTDB and queried by the Electric shell
3. **Localhost-first workflow** - reliable dev/prod-like boot before deeper platform work
4. **Tailwind + Garden styling** - utility CSS plus generated tokens/classes
5. **UIx sidecar** - a small React surface mounted beside the Electric runtime
6. **Localhost-first Electric workflow** - one honest runtime on `localhost`

The longer-term vision still includes:

1. **Everything is an Object** - Smalltalk philosophy applied to UI
2. **Erase the Network** - Electric's cross-boundary computation
3. **Time Travel** - XTDB's bitemporal database capabilities
4. **Spatial Programming** - 3D interface with Three.js
5. **Malleability** - Live editing while running

---

## Specification Hierarchy

```
openspec/
├── specs/
│   ├── 00-index.md              # THIS FILE - Root index
│   ├── 00-projectile.md         # Project root spec (vision, objectives, constraints)
│   │
│   ├── 01-electric-runtime.md   # Electric Clojure v3 configuration & patterns
│   ├── 02-xtdb-schema.md        # XTDB v2 bitemporal database schema
│   ├── 03-frontend-architecture.md # Component hierarchy, routing, styling
│   ├── 04-migration-plan.md     # Squint to Electric migration strategy
│   │
│   ├── 05-backend-architecture.md # System lifecycle, query layer, sync engine
│   ├── 06-wasm-integration.md   # WASM module loading (Ada, Fortran)
│   ├── 07-threejs-integration.md # 3D rendering with Three.js
│   └── 08-garden-css.md         # Programmatic CSS generation
│
│   ├── 09-sanity-integration.md # Historical Sanity integration notes
│   ├── 10-deployment.md          # Local build/runtime delivery and Docker baseline
│   └── 11-nix-environment.md    # Reproducible development environment
│
└── changes/
    ├── 001-initial-openspec.md   # Initial OpenSpec structure
    ├── 002-completion-of-openspec.md # All specs completed
    ├── 003-visual-superset.md    # Visual parity and migration track
    ├── 004-content-first-launch.md # Job-application-ready launch plan
    ├── 005-localhost-first-baseline.md # Single honest local development baseline
    ├── 006-astro-sanity-preview-track.md # Historical Astro + Sanity live preview migration
    ├── 007-stack-homecoming.md   # Electric + XTDB + Tailwind + Garden + UIx baseline
    └── 008-production-runtime-hardening.md # Boot/runtime/release hardening for production work
    ├── 009-functional-portfolio-baseline.md # Functional-first portfolio delivery track
    ├── 010-electric-backend-baseline.md # XTDB-backed Electric database plan
    ├── 011-electric-homecoming.md # Remove Astro/Studio and restore the single Electric stack
    └── 012-live-demo-portfolio-backbone.md # Editorial + embedded-demo portfolio track
```

---

## Navigation Map

### 🎯 Core Architecture (Must Read First)

| ID | Specification | Status | Description |
|----|---------------|--------|-------------|
| `00-projectile` | [Project Root Spec](./00-projectile.md) | ✅ Complete | Vision, objectives, architecture, constraints |
| `01-electric-runtime` | [Electric Runtime](./01-electric-runtime.md) | ✅ Complete | Cross-boundary computation, differential dataflow |
| `02-xtdb-schema` | [XTDB Schema](./02-xtdb-schema.md) | ✅ Complete | Bitemporal database, queries, transactions |
| `03-frontend-architecture` | [Frontend Architecture](./03-frontend-architecture.md) | ✅ Complete | Electric shell, routing, sections, and styling |

### 📁 Implementation Specs

| ID | Specification | Status | Description |
|----|---------------|--------|-------------|
| `04-migration-plan` | [Migration Plan](./04-migration-plan.md) | ✅ Complete | Squint → Electric conversion strategy |
| `05-backend-architecture` | [Backend Architecture](./05-backend-architecture.md) | ✅ Complete | System lifecycle, query layer, sync engine |
| `06-wasm-integration` | [WASM Integration](./06-wasm-integration.md) | ✅ Implemented | Ada/Fortran native compute in browser |
| `07-threejs-integration` | [Three.js Integration](./07-threejs-integration.md) | ✅ Implemented | 3D rendering and spatial UI |
| `08-garden-css` | [Garden CSS](./08-garden-css.md) | ✅ Implemented | Programmatic styling system |
| `09-sanity-integration` | [Sanity Integration](./09-sanity-integration.md) | ⏸ Superseded | Historical Sanity integration notes |

### ⚙️ Infrastructure Specs

| ID | Specification | Status | Description |
|----|---------------|--------|-------------|
| `10-deployment` | [Deployment](./10-deployment.md) | ✅ Active | Local build/runtime delivery and Docker baseline |
| `11-nix-environment` | [Nix Environment](./11-nix-environment.md) | ✅ Complete | Reproducible development toolchain |

### 📝 Change Log

| ID | Change | Status | Date |
|----|--------|--------|------|
| `001` | [Initial OpenSpec Structure](../changes/001-initial-openspec.md) | ✅ Implemented | 2024-04-20 |
| `002` | [Completion of OpenSpec Documentation](../changes/002-completion-of-openspec.md) | ✅ Implemented | 2024-04-20 |
| `003` | [Visual Superset from Portfolio Forever](../changes/003-visual-superset.md) | 🔄 In Progress | 2026-04-20 |
| `004` | [Content-First Launch for Job Applications](../changes/004-content-first-launch.md) | ✅ Active | 2026-04-20 |
| `005` | [Localhost-First Electric Baseline](../changes/005-localhost-first-baseline.md) | ✅ Active | 2026-04-20 |
| `006` | [Astro + Sanity Preview Track](../changes/006-astro-sanity-preview-track.md) | ⏸ Superseded | 2026-04-20 |
| `007` | [Stack Homecoming](../changes/007-stack-homecoming.md) | ✅ Active | 2026-04-20 |
| `008` | [Production Runtime Hardening](../changes/008-production-runtime-hardening.md) | ✅ Active | 2026-04-20 |
| `009` | [Functional Portfolio Baseline](../changes/009-functional-portfolio-baseline.md) | ⏸ Superseded | 2026-04-20 |
| `010` | [Electric Backend Baseline](../changes/010-electric-backend-baseline.md) | ✅ Active | 2026-04-20 |
| `011` | [Electric Homecoming](../changes/011-electric-homecoming.md) | ✅ Active | 2026-04-20 |
| `012` | [Live Demo Portfolio Backbone](../changes/012-live-demo-portfolio-backbone.md) | ✅ Active | 2026-04-20 |

---

## Quick Start Guide

### For New Contributors

1. **understand the vision** → Read `00-projectile.md`
2. **learn the active runtime** → Read `01-electric-runtime.md` and `03-frontend-architecture.md`
3. **understand deferred platform work** → Check `02-xtdb-schema.md`
4. **set up environment** → Follow `11-nix-environment.md`
5. **start developing** → Run `./bin/dev` or `clojure -M:dev -m dev`

### For Specific Tasks

| Task | Start Here |
|------|------------|
| Add a new section or component | `03-frontend-architecture.md` |
| Add a database query | `02-xtdb-schema.md`, `05-backend-architecture.md` |
| Add WASM functionality | `06-wasm-integration.md` |
| Add 3D feature | `07-threejs-integration.md` |
| Add blog post type | `09-sanity-integration.md`, `05-backend-architecture.md` |
| Stabilize localhost workflow | `03-frontend-architecture.md`, `005-localhost-first-baseline.md` |
| Stabilize the Electric shell | `011-electric-homecoming.md`, `03-frontend-architecture.md` |
| Deploy to production | `10-deployment.md` |

---

## Specification Status Overview

### By Status

| Status | Count | Specs |
|--------|-------|-------|
| ✅ Active | 8 | 00-index, 00-projectile, 01, 02, 03, 04, 05, 10 |
| ✅ Implemented | 3 | 06, 07, 08 |
| ✅ Complete | 1 | 11 |
| ⏸ Superseded | 1 | 09 |

### Recent Updates

| Date | Spec | Change |
|------|------|--------|
| 2024-04-20 | All | Initial creation |
| 2024-04-20 | 05-10 | Added implementation details |
| 2024-04-20 | 00-index | Created root index |
| 2026-04-20 | 003 | Added visual superset migration track |
| 2026-04-20 | 004 | Added content-first launch track for hiring readiness |
| 2026-04-20 | 005 | Added localhost-first baseline for the active Electric shell |
| 2026-04-20 | 006 | Added Astro + Sanity preview migration track |
| 2026-04-20 | 007 | Landed Electric + XTDB + Tailwind + Garden + UIx stack delivery |
| 2026-04-20 | 008 | Hardened runtime boot, release flow, and deployment docs |
| 2026-04-20 | 009 | Added functional-first portfolio execution track |
| 2026-04-20 | 010 | Added XTDB-backed Electric backend execution track |
| 2026-04-20 | 011 | Added Astro/Studio removal and single-runtime Electric execution track |
| 2026-04-20 | 012 | Added live-demo portfolio backbone plan for embedded works and stronger public proof |

---

## Validation Checklist

Use this checklist to verify OpenSpec documentation quality:

### For Each Specification

- [ ] Has valid ID (two digits, kebab-case)
- [ ] Has type (Projectile, Subspec, Change, Architecture, etc.)
- [ ] Has status (Draft, Active, Implemented, Complete)
- [ ] Has author
- [ ] Has creation date
- [ ] Has parent spec (if applicable)
- [ ] Has related specs (if applicable)
- [ ] Has related files (if applicable)
- [ ] Has clear summary
- [ ] Has architecture diagrams (ASCII)
- [ ] Has implementation details with code examples
- [ ] Has motivation (Problem/Solution/Benefits)
- [ ] Has validation strategy
- [ ] Has timeline
- [ ] Has acceptance criteria
- [ ] Has related links

### For Change Documents

- [ ] Has valid ID (three digits, kebab-case)
- [ ] Has change type
- [ ] Has status
- [ ] Has author
- [ ] Has creation date
- [ ] Has relevant specs
- [ ] Has impact analysis
- [ ] Has implementation details
- [ ] Has validation
- [ ] Has timeline
- [ ] Has acceptance criteria

---

## File Structure Conventions

### Specification Files

```markdown
# Specification: <Title>

> **ID**: `<id>`
> **Type**: <type>
> **Status**: <status>
> **Author**: @<author>
> **Parent Spec**: `<parent-id>`
> **Related Specs**: `<相关-spec-ids>`
> **Related Files**: `<file-paths>`

---

## Summary

<Brief description of what this spec covers>

---

## Architecture

<ASCII diagram explaining the architecture>

---

## Implementation Details

<Code examples, configuration snippets>

---

## Motivation

**Problem**: <What problem does this solve?>

**Solution**: <How does this solve it?>

**Benefits**: <What are the benefits?>

---

## Validation

<How to verify this spec is correctly implemented>

---

## Timeline

<Key milestones and dates>

---

## Acceptance Criteria

<Checklist of what must be true for this spec to be complete>

---

## Related

<Links to related specs, documentation, references>
```

### Change Files

```markdown
# Change: <Title>

> **ID**: `<id>`
> **Type**: Change
> **Status**: <status>
> **Author**: @<author>
> **Created**: <date>
> **Relevant Specs**: `<spec-ids>`

---

## Summary

<Brief description of the change>

---

## Details

<What files were created/modified/deleted>

---

## Motivation

**Problem**: <What problem does this change address?>

**Solution**: <How does this change solve it?>

**Benefits**: <What benefits does this provide?>

---

## Impact

<Before/After comparison or impact analysis>

---

## Implementation

<Commands, code snippets, or steps taken>

---

## Validation

<How this change was verified>

---

## Timeline

<Key dates and events>

---

## Acceptance Criteria

<Checklist for this change>

---

## Related

<Links to related specs, files, references>
```

---

## Project Statistics

| Metric | Value |
|--------|-------|
| Total Specifications | 12 |
| Total Changes | 2 |
| Total Lines of Documentation | ~5,000+ |
| Code Examples | 50+ |
| ASCII Diagrams | 10+ |
| Acceptance Criteria | 100+ |

---

## Version History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0.0 | 2024-04-20 | @stussysenik | Initial OpenSpec documentation suite |
| 1.0.1 | 2024-04-20 | @stussysenik | Completed all spec implementation details |

---

## Questions & Support

For questions about OpenSpec or this project:

- **OpenSpec Documentation**: https://github.com/Fission-AI/OpenSpec
- **Project Issues**: (GitHub issues link)
- **Author**: @stussysenik

---

> **Note**: This index is auto-generated and should be updated whenever new specs are added or existing ones are significantly modified.
