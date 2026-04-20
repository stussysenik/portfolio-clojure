# Portfolio Clojure

Single-runtime portfolio repo built on:

- Electric Clojure
- XTDB 1.x on RocksDB
- UIx
- Tailwind CSS
- Garden CSS
- shadow-cljs

The active application path is:

- `src/portfolio/main.cljc`
- `src/portfolio/ui/*`
- `src/portfolio/db/*`
- `src/portfolio/xtdb_node.clj`
- `src/portfolio/data/public_content.cljc`
- `src-dev/dev.cljc`
- `src-prod/prod.cljc`

## Quick Start

Requirements:

- JDK 17+
- Clojure CLI
- Node.js 18+

Install dependencies:

```bash
clojure -P
npm install
```

Start the local development runtime:

```bash
./bin/dev
```

Start the prod-like local runtime:

```bash
./bin/prod
```

Build styles and the production client bundle without starting Jetty:

```bash
./bin/build
```

Run a browser smoke check against the prod-like shell:

```bash
npm run verify:browser
```

Default app URL is `http://localhost:8080`. The runtime can shift to the next free port automatically, or you can override it:

```bash
PORT=8090 ./bin/dev
./bin/prod --port 8091
```

Equivalent raw commands:

```bash
clojure -M:dev -m dev
clojure -M:prod -m prod
```

## Workflow

Normal loop:

1. Run `./bin/dev`
2. Edit `src/portfolio/ui/*` or `src/portfolio/data/public_content.cljc`
3. Let Electric sections read through `portfolio.db.queries`
4. Verify the shell on the logged localhost URL

If you change Tailwind or Garden tokens, rerun `npm run build:styles` or restart `./bin/dev`.

XTDB boots locally during dev/prod startup, seeds the authored `.cljc` content, and serves the UI through the shared query layer.
`npm run verify:browser` builds the app, starts `./bin/prod` on a dedicated local port, and confirms the shell plus UIx sidecar render in headless Chromium.

## Local Git

Install the local commit hook once if you want Conventional Commit enforcement:

```bash
npm run hooks:install
```

This repo is intended for local git commits and private deployment workflows, not package/release publishing.

## Project Layout

```text
src/
  portfolio/
    main.cljc
    data/public_content.cljc
    db/
    ui/
    xtdb_node.clj
src-dev/
  dev.cljc
src-prod/
  prod.cljc
src-build/
  build.clj
openspec/
  specs/
  changes/
resources/public/
  portfolio/index.dev.html
  portfolio/index.prod.html
  garden.css
```

## OpenSpec

Use these first:

- `openspec/specs/00-index.md`
- `openspec/specs/03-frontend-architecture.md`
- `openspec/specs/05-backend-architecture.md`
- `openspec/changes/010-electric-backend-baseline.md`
- `openspec/changes/011-electric-homecoming.md`

Validate OpenSpec with:

```bash
./openspec/validate.sh
```

## Legacy Fallback

`resources/public/index.html`, `src/portfolio/simple_server.clj`, and `bin/start-simple-server` remain only as a static verification fallback. They are not part of the normal workflow.
