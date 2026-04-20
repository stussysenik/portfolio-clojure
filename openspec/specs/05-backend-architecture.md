# Specification: Backend Architecture

> **ID**: `05-backend-architecture`
> **Type**: Architecture
> **Status**: Active
> **Author**: @me
> **Parent Spec**: `00-projectile`
> **Related Specs**: `01-electric-runtime`, `02-xtdb-schema`

---

## 🎯 Summary

This specification defines the **backend architecture** for the Designer's OS Portfolio, focusing on the integration between Electric Clojure v3, XTDB v2, and the system lifecycle management.

---

## 🏗️ Core Architecture

The backend operates as a **bitemporal, reactive data engine** that erases the network boundary between the JVM (server) and the Browser (client).

### 1. System Lifecycle (`portfolio.system`)

The system uses a simple `delay` based singleton for the database node and an explicit `e/serve!` call for the Electric runtime.

- **XTDB Node**: Started using configuration from `xtdb.edn`.
- **Electric Server**: Started using configuration from `electric.edn`.
- **Initialization**: Automatically submits initial schema and seeds initial data via `portfolio.db.seeds` on startup.

### 2. Database Layer (`portfolio.db.queries`)

A dedicated query layer provides an abstraction over XTDB Datalog queries.

- **Datalog Abstraction**: Standardized `q` and `submit-tx` functions.
- **Entity Accessors**: High-level functions for portfolio items, blog posts, CV data, and notes.
- **Bitemporal Support**: Functions for "as-of" queries to support time-travel features.
- **Spatial Queries**: Note retrieval based on 3D coordinate proximity.

### 3. Sync Engine (`portfolio.admin.*`)

The sync engine handles data ingestion and consistency across multiple sources.

- **Sanity Sync**: Pulls content from Sanity.io and pushes to XTDB.
- **Staging Logic**: Maintains a staging area for drafts before they are committed to the primary "live" timeline.
- **Takeouts**: Export functionality for bitemporal data snapshots.

---

## 🔧 Technical Components

### XTDB Integration

```clojure
(defonce xtdb-node
  (delay
    (let [config (-> "xtdb.edn" slurp edn/read-string :xtdb :node)
          node (xt/start-node config)]
      node)))
```

### Electric Server Execution

```clojure
(defn start-electric-server []
  (let [config (-> "electric.edn" slurp edn/read-string :electric)]
    (e/serve! config)))
```

---

## 📋 Implementation Patterns

### 1. Differential Dataflow
Server-side queries in Electric automatically propagate changes to the client. When data in XTDB changes, only the delta is sent over the WebSocket.

### 2. Transaction Management
All mutations MUST be performed through `xt/submit-tx` to ensure bitemporal integrity.

### 3. Error Handling
Server-side exceptions in Electric are caught and can be handled via standard Clojure `try/catch` or propagated to the client for UI feedback.

---

## ✅ Motivation

**Problem**: Traditional REST/GraphQL APIs create significant boilerplate for state synchronization and lack native support for time-traveling data.

**Solution**: By combining Electric's transparent RPC with XTDB's bitemporal model, we achieve a "zero-API" architecture where the UI directly queries the database state.

---

## 🧪 Validation

- **Unit Tests**: Test `portfolio.db.queries` against an in-memory XTDB node.
- **Integration Tests**: Verify Electric server starts and accepts WebSocket connections.
- **Performance**: Monitor WebSocket traffic for differential dataflow efficiency.

---

## 📅 Timeline

- [x] Initial XTDB setup
- [x] Query layer implementation
- [x] Seeding engine (`src/portfolio/db/seeds.clj`)
- [ ] Admin sync engine refinement
- [x] Production-ready Docker configuration

