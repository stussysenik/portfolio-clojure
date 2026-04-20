# Change: Visual Superset from Portfolio Forever

> **ID**: `003`
> **Type**: Change
> **Status**: In Progress
> **Author**: @stussysenik
> **Created**: 2026-04-20
> **Relevant Specs**: `00-projectile`, `01-electric-runtime`, `03-frontend-architecture`, `08-garden-css`

---

## Summary

Visually superset `portfolio-forever` (SvelteKit production app) into `portfolio-clojure`, achieving full visual parity then extending with unique Clojure-only features (bitemporal time travel, Smalltalk inspector, live scratchpad, XTDB-backed admin).

This change also resolves the **critical Electric dependency blocker** by switching to the open-source Electric version.

---

## Source Reference

`portfolio-forever` at `~/Desktop/portfolio-forever` — production SvelteKit + Convex portfolio with:
- 5 themes (Minimal, B&W, Studio, Terminal, Darkroom) + 2 matrix modes (brutalist, night-vision)
- 9 switchable fonts (Inter, Rubik, Helvetica, Crimson Pro, Times, IBM Plex Mono, JetBrains Mono, Fira Code, Space Grotesk)
- 18+ pages/sections with dynamic data from Convex
- Command palette (vim-style key sequences)
- Reader mode, feature flags, staged admin changes
- oklch-based color system, golden-ratio spacing, 12-column grid
- Footer terminal bar with availability status
- Mobile navigation (hybrid accordion)
- Rich assets (11 videos, 12 preview images, 5 screenshots)

---

## Phases

### Phase A: Unblock Runtime (P0)

**Goal**: Get the Electric app actually running.

1. Switch `deps.edn` from proprietary `hyperfiddle/electric:10.815.576` to open-source `com.hyperfiddle/electric` (latest available on Clojars)
2. Update `electric.edn` compiler config for open-source Electric API
3. Update `system.clj` entry point for open-source Electric
4. Verify `clojure -M -m portfolio.system` starts and serves the app

### Phase B: Design System Migration (P0)

**Goal**: Full visual parity with portfolio-forever's design system.

1. **CSS Custom Properties System** — Port the 1706-line `app.css` from portfolio-forever into Garden CSS + Tailwind hybrid:
   - Theme tokens (5 themes via `data-theme` attribute)
   - Font tokens (9 fonts via `data-font` attribute)  
   - Matrix mode tokens (2 modes via `data-matrix` attribute)
   - Color palette (oklch-based backgrounds, category colors, highlight row colors)
   - Spacing scale (golden-ratio-based `--space-*` tokens)
   - Typography scale (fluid `clamp()`-based `--font-size-*` tokens)
   - Z-index scale
   - Animation keyframes

2. **Tailwind Config Update** — Extend `tailwind.config.js` with all custom tokens from portfolio-forever

3. **Theme Switcher Component** — Port `ThemeSwitcher.svelte` to Electric Hiccup
4. **Font Switcher Component** — Port `FontSwitcher.svelte` to Electric Hiccup

### Phase C: Layout & Navigation (P0)

**Goal**: Production-quality layout shell matching portfolio-forever.

1. **OS Shell Layout** — Full rewrite of `app.clj` os-shell:
   - Fixed header with backdrop blur, profile name, nav
   - 3 nav paradigms (hybrid accordion, sidebar, drawer) via site-mode store
   - Mobile hamburger menu
   - Footer terminal bar (edition text, current path, availability dot, theme/font controls)
   
2. **Navigation** — Port all 18 routes from portfolio-forever:
   - `/` Home (Hero)
   - `/works` Works
   - `/talks` Talks
   - `/cv` CV
   - `/blog` + `/blog/[slug]` Blog
   - `/likes` Likes
   - `/gifts` Gifts
   - `/process` Process
   - `/gallery` Gallery
   - `/terminal` Terminal
   - `/academia` Academia
   - `/media` Media
   - `/os` OS
   - `/labs` Labs
   - `/minor` Minor
   - `/scratchpad` Scratchpad
   - Plus: `/topology` (unique), `/inspector` (unique)

3. **Command Palette** — Port vim-style keyboard shortcuts from portfolio-forever

### Phase D: Section Visual Parity (P1)

**Goal**: Each section matches portfolio-forever's visual quality.

1. **Hero Section** — Port full hero with ASCII donut/wave animations, name, tagline, status indicators
2. **Works Section** — Port colorful works table with highlight rows, case study view
3. **CV Section** — Connect rich `data/cv.clj` data (7 experiences, 4 education, awards) to UI
4. **Gallery Section** — Add video support (Mux or native HTML5 video)
5. **Blog Section** — Add slug routing, KaTeX math support, tag filtering
6. **Terminal Section** — Enhance with full command OS (filesystem, fortune cookies)
7. **Likes/Gifts/Minor/Talks/Academia** — Port portfolio-forever's visual patterns for each
8. **Scratchpad** — Port with localStorage persistence, dice/coin/8-ball/color tools
9. **Media Section** — New section from portfolio-forever
10. **Labs Section** — Add WebGPU/WASM feature detection, iframe sandbox

### Phase E: Store Fixes (P1)

**Goal**: All stores work as native Electric atoms.

1. `stores/staged_flags.clj` — Remove Svelte interop, rewrite as Electric atom + XTDB persistence
2. `stores/admin_view.clj` — Remove Svelte interop, rewrite as Electric atom
3. `stores/admin_drafts.clj` — Remove Svelte interop, rewrite as Electric atom + dirty tracking
4. `stores/controls.clj` — Add theme/font/matrix persistence to localStorage
5. `stores/site_mode.clj` — Add nav paradigm, preview mode, reader mode

### Phase F: Admin System (P2)

**Goal**: Working admin CMS backed by XTDB (not Convex).

1. Replace `admin/agent_interface.clj` Svelte imports with XTDB mutations
2. Replace `admin/sync_engine.clj` Svelte/Convex with Electric cross-tab sync
3. Replace `admin/staging.clj` Convex mutations with XTDB staging
4. Replace `convex/client.clj` with XTDB client
5. Port admin UI (section builder, section picker, drag-to-reorder, preview pane)

### Phase G: Unique Clojure Extensions (P2)

**Goal**: Features only possible in the Clojure stack that go BEYOND portfolio-forever.

1. **Bitemporal Time Slider** — XTDB history scrubbing for all portfolio data
2. **Smalltalk Inspector** — Right-click any element to inspect its data/identity
3. **Live Scratchpad** — Clojure code editor with server-side execution
4. **Reader Mode** — Stripped-down reading view (from portfolio-forever + enhanced with bitemporal)
5. **Garden CSS Live Reload** — Modify CSS tokens while app is running
6. **WASM Compute** — Ada/Fortran compiled modules running in browser

### Phase H: Assets & Infrastructure (P3)

1. Port static assets (videos, preview images, favicon, connections.json, cv.jsonld)
2. Add Google Fonts loading for all 9 fonts
3. Add docker-compose.yml, railway.json, fly.toml
4. Add GitHub Actions CI/CD
5. Add Playwright E2E tests
6. Add clj-kondo config, cljfmt config

---

## Impact Analysis

### Before (Current State)
- App cannot start (proprietary Electric dep)
- Single dark theme only
- No theme/font switching
- No mobile navigation
- 3 broken stores (Svelte interop)
- Entire admin system broken (Svelte/Convex interop)
- No assets (zero images/videos)
- 8 of 18 routes missing from nav
- No command palette, reader mode, footer bar
- No tests, CI/CD, deployment configs

### After (Target State)
- App runs on open-source Electric + XTDB
- 5 themes + 2 matrix modes + 9 fonts
- Full mobile + desktop navigation (3 paradigms)
- All stores working as Electric atoms
- Admin CMS backed by XTDB with staging
- All assets ported + Google Fonts loaded
- 20+ routes including unique Clojure ones
- Command palette, reader mode, footer terminal bar
- Bitemporal time travel, Smalltalk inspector, live scratchpad
- Tests, CI/CD, deployment configs

---

## Acceptance Criteria

- [ ] `clojure -M -m portfolio.system` starts and serves the app
- [ ] All 5 themes switch correctly (keyboard `T` + UI)
- [ ] All 9 fonts switch correctly (keyboard `F` + UI)
- [ ] Matrix modes work (brutalist, night-vision)
- [ ] Mobile navigation works (hamburger menu)
- [ ] All 20+ routes render with content
- [ ] Footer terminal bar shows edition, path, availability, theme/font controls
- [ ] Command palette opens with `?` key
- [ ] Reader mode toggles with `R` key
- [ ] No Svelte interop imports remain in any `.clj` file
- [ ] Admin staging works with XTDB
- [ ] Bitemporal time slider scrubs portfolio history
- [ ] Smalltalk inspector shows any element's data
- [ ] Live scratchpad executes Clojure code server-side
- [ ] Assets (favicon, preview images, videos) load correctly
- [ ] Lighthouse score > 90

---

## Related

- `00-projectile.md` — Project root spec
- `01-electric-runtime.md` — Electric patterns
- `03-frontend-architecture.md` — Component hierarchy
- `08-garden-css.md` — Programmatic CSS
- `portfolio-forever` at `~/Desktop/portfolio-forever` — Visual source reference
