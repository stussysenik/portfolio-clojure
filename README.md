# Portfolio Clojure

ClojureScript components library for Portfolio Forever (SvelteKit project).

## Quick Start

```bash
npm install
npm run watch
```

This compiles `.cljs` files to `.mjs` ES modules that the Svelte project imports via `$lib/clj/portfolio/*` paths.

## Commands

| Command | Description |
|---------|-------------|
| `npm run watch` | Watch & recompile on changes |
| `npm run compile` | Compile all files once |

## Structure

```
src/lib/clj/portfolio/
├── admin/       # Admin components
├── sections/    # Portfolio sections
├── stores/      # State stores
├── terminal/    # Terminal code
├── utils/       # Utilities
└── ...
```

## Integration

This repo is linked to `portfolio-forever` via symlinks:
- `portfolio-forever/squint.edn` → `portfolio-clojure/squint.edn`
- `portfolio-forever/src/lib/clj/` → `portfolio-clojure/src/lib/clj/`

The Svelte project automatically uses the compiled `.mjs` files through these symlinks.
