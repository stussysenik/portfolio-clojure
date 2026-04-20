# Portfolio Verification Report

> **Date:** 2026-04-20
> **Status:** Verified against the active Electric + XTDB stack

---

## Summary

The repository has been verified against the current delivered baseline:

- Electric shell as the active runtime
- XTDB 1.x seeded from `public_content.cljc`
- Tailwind and Garden both served by the public app
- UIx mounted as a client-side sidecar
- semantic-release dry-run working on `main`

This replaces the older fallback-only verification story.

---

## Commands Verified

```bash
./openspec/validate.sh
./bin/build
clojure -M:prod -e "(require 'prod) (println :prod-ok)"
clojure -M -e "(require '[portfolio.xtdb-node :as node] '[portfolio.db.queries :as db]) (node/init!) (println (db/get-runtime-summary))"
npm run release:check
```

Observed results:

- OpenSpec validates against the current spec and change set
- the production client bundle is emitted successfully by `shadow-cljs release prod`
- XTDB boots and returns a seeded runtime summary
- the release dry-run resolves successfully on `main`
- the production HTML references both `/portfolio/css/main.css` and `/garden.css`

---

## Runtime Notes

- `./bin/dev` now reuses an existing project `shadow-cljs` instance instead of failing immediately on the common localhost collision case
- `dev` and `prod` both support `PORT`, `PORTFOLIO_PORT`, and `--port`
- if the requested app port is busy, the runtime shifts to the next available local port

---

## Remaining Gaps

The following are still follow-on work rather than verified deliverables:

- hosted deployment target selection
- CI/CD automation
- containerized production runtime
