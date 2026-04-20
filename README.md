# Portfolio Clojure

ClojureScript components library for the portfolio project.

## Structure

This repository contains all ClojureScript source files that were previously part of `portfolio-forever`. The files are organized under `src/lib/clj/portfolio/` to maintain compatibility with the original squint configuration.

## Usage

This is a **compile-time library** meant to be used within the main SvelteKit portfolio project. The compiled JavaScript modules are consumed by Svelte components.

### Compilation

```bash
# Compile all ClojureScript files
npm run compile

# Or compile a single file
npx squint compile src/lib/clj/portfolio/core.cljs --output-dir src/lib/clj --paths src/lib/clj

# Watch mode for development
npm run watch
```

### Integration

The main portfolio project should include the compiled `.mjs` files from this repository. The `squint.edn` configuration defines module exports that map to SvelteKit's import paths.

## Project Configuration

- **Squint Config**: `squint.edn` - Defines source paths, output directory, and module exports
- **Build Tool**: `squint-cljs` - ClojureScript to ES module compiler
- **Source Path**: `src/lib/clj` - Where `.cljs` source files are located
- **Output Path**: `src/lib/clj` - Where `.mjs` compiled files are written

## Directory Structure

```
src/lib/clj/portfolio/
├── admin/          # Admin-related components
├── command_os/     # Command OS functionality
├── components/     # Reusable components
├── convex/         # Convex database client
├── data/           # Data models and configurations
├── sections/       # Portfolio section components
├── stores/         # State management stores
├── terminal/       # Terminal-related code
├── ui/             # UI utilities
└── utils/          # Utility functions
```
