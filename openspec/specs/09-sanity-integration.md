# Specification: Sanity.io CMS Integration

> **ID**: `09-sanity-integration`
> **Type**: Integration
> **Status**: Draft
> **Author**: @me
> **Parent Spec**: `05-backend-architecture`
> **Related Files**: `src/portfolio/sanity/client.clj`

---

## 🎯 Summary

This specification defines the integration with **Sanity.io** as a headless CMS for blog content and external media management.

---

## 🏗️ Architecture

The integration follows a "Sync-and-Serve" pattern where content is managed in Sanity but cached/mirrored in XTDB for unified querying.

### 1. API Client (`portfolio.sanity.client`)

- **GROQ Queries**: Uses the Graph-Relational Object Query language to fetch structured content.
- **REST API**: Communicates via Sanity's HTTP API using standard Clojure HTTP clients.
- **Environment Management**: Configuration for Project ID, Dataset, and API Tokens is managed via environment variables.

### 2. Content Syncing

- **Sync Engine**: Periodically fetches updates from Sanity and transforms them into XTDB entities.
- **Bitemporal Mapping**: Sanity's `_updatedAt` timestamp is mapped to XTDB's valid-time to maintain a historical record of content changes.

---

## 🔧 Technical Components

### GROQ Query Example

```groq
*[_type == "post"]{
  title,
  "slug": slug.current,
  publishedAt,
  body
}
```

### Clojure Client Usage

```clojure
(defn get-all-posts []
  (fetch-groq "*[_type == 'post']{...}"))
```

---

## 📋 Integration Patterns

### 1. Headless Content Management
The portfolio UI never communicates directly with Sanity at runtime (except perhaps for images). All content is served through the Electric server from the local XTDB node.

### 2. Media Optimization
Sanity's Image Pipeline is used to serve responsive, optimized images by appending transformation parameters to the image URLs.

---

## ✅ Motivation

**Problem**: Managing long-form blog content or media assets directly in a bitemporal database like XTDB can be cumbersome without a dedicated authoring UI.

**Solution**: Sanity provides a world-class editing experience while the portfolio maintains full technical control by mirroring the content into its own data engine.

---

## 🧪 Validation

- **Sync Reliability**: Verify content from Sanity is correctly reflected in XTDB after a sync.
- **Query Performance**: Ensure GROQ queries are efficient and return only necessary data.
- **Environment Security**: Verify API tokens are not leaked or hardcoded.

---

## 📅 Timeline

- [x] Basic Sanity client implementation
- [x] Sample GROQ queries for posts
- [ ] Automated sync task
- [ ] Image transformation helpers
