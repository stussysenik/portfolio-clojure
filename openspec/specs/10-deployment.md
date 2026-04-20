# Specification: Deployment and Infrastructure

> **ID**: `10-deployment`
> **Type**: Infrastructure
> **Status**: Active
> **Author**: @stussysenik
> **Parent Spec**: `00-projectile`
> **Related Specs**: `01-electric-runtime`, `03-frontend-architecture`, `05-backend-architecture`, `08-garden-css`
> **Related Files**: `bin/build`, `bin/dev`, `bin/prod`, `package.json`, `Dockerfile`, `.dockerignore`, `tests/browser-smoke.cjs`

---

## Summary

The current deployment story is a **production-like local build and runtime pipeline**:

- build styles and the Electric client bundle locally
- serve the production shell through `clojure -M:prod -m prod`
- allow runtime port overrides through env vars or `--port`
- keep deployment discipline local and repo-scoped

This spec is intentionally narrower than the older Docker-and-CI aspiration. It documents what is actually operational today.

---

## Architecture

```text
+------------------------------------------------------------------+
|                     DEPLOYMENT / RELEASE FLOW                     |
+------------------------------------------------------------------+
|                                                                  |
|  Source tree                                                     |
|    |                                                             |
|    v                                                             |
|  +-----------------------+                                       |
|  | npm run build:styles  |  Tailwind + Garden output             |
|  +-----------+-----------+                                       |
|              |                                                   |
|              v                                                   |
|  +-----------------------+                                       |
|  | shadow-cljs release   |  production browser bundle            |
|  | build :prod           |                                       |
|  +-----------+-----------+                                       |
|              |                                                   |
|              v                                                   |
|  +-----------------------+                                       |
|  | clojure -M:prod -m    |  Jetty + Electric websocket           |
|  | prod                  |                                       |
|  +-----------+-----------+                                       |
|              |                                                   |
|              v                                                   |
|  +-----------------------+                                       |
|  | Local git policy      |  scoped commits + documented commands |
|  | on main               |                                       |
|  +-----------------------+                                       |
+------------------------------------------------------------------+
```

---

## Build and Runtime

### 1. Asset Build

The supported production build entrypoint is:

```bash
./bin/build
```

That performs:

1. Tailwind build into `resources/public/css/main.css`
2. Garden build into `resources/public/garden.css`
3. `shadow-cljs --force-spawn release prod`

### 2. Prod-Like Local Runtime

The supported production-like boot entrypoint is:

```bash
./bin/prod
```

Equivalent raw JVM entrypoint:

```bash
clojure -M:prod -m prod
```

The runtime serves:

- `resources/public/portfolio/index.prod.html`
- compiled browser assets from `resources/public/portfolio/js`
- Tailwind and Garden CSS
- the Electric websocket endpoint

### 3. Port Selection

The runtime supports:

- `PORT`
- `PORTFOLIO_PORT`
- `--port <n>`

If the requested port is already occupied, the runtime selects the next available local port instead of failing immediately. This keeps localhost verification and production-like testing usable in a busy workspace.

---

## Local Delivery Discipline

### Conventional Commits

Local commits are linted through `.githooks/commit-msg` and `commitlint.config.cjs`.

The repository expects Conventional Commits so release intent is machine-readable.

There is no package or registry publishing workflow in the active stack.

The intended discipline is:

- use scoped local commits
- keep the worktree understandable
- verify `./bin/build` and `./bin/prod` before treating a change as deployment-ready

---

## Validation

The deployment path is considered healthy when all of the following are true:

- `./bin/build` completes successfully
- `./bin/prod` serves the portfolio shell with built assets
- `npm run verify:browser` completes successfully against the prod-like runtime
- `./openspec/validate.sh` succeeds
- the worktree boundary for deployment changes is understandable

---

## Intentionally Not Claimed

This specification does not currently claim:

- a working Docker production image
- GitHub Actions CI/CD automation
- registry publishing or hosted rollout orchestration

Those are follow-on infrastructure tasks. The repository is production-disciplined locally first.
