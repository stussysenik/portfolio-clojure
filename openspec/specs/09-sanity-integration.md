# Specification: Sanity.io CMS Integration

> **ID**: `09-sanity-integration`
> **Type**: Integration
> **Status**: Superseded
> **Author**: @stussysenik
> **Parent Spec**: `05-backend-architecture`
> **Related Files**: `src/portfolio/sanity/client.clj`

---

## Summary

This specification now covers historical Sanity integration work.

It is kept as reference only and is not part of the active runtime baseline.

It covers two historical Sanity integration eras:

1. the older **sync-and-serve XTDB design**, preserved here as reference architecture
2. the later **Astro + Studio preview experiment**, which has now been removed from the active repo path

The current portfolio baseline does **not** use Sanity at runtime. The active stack is Electric + XTDB + local authored `.cljc` content.

---

## Historical Integration

The removed Astro-era Sanity path was:

- Sanity data fed a separate frontend preview surface
- draft preview and visual editing were handled outside the Electric runtime
- Studio-specific tooling targeted that separate preview application
- the path existed as an experiment for authoring and preview, not as the long-term public runtime

That path is no longer active. The repo now has a simpler boundary:

1. Electric is the only public application runtime
2. XTDB is the only active runtime database
3. Sanity remains documented only as a historical or future authoring reference

---

## Architecture

The integration uses a decoupled architecture where Sanity acts as the **authoring source of truth**, while XTDB serves as the **runtime data store**.

```
+------------------------------------------------------------------+
|                  SANITY.IO INTEGRATION ARCHITECTURE                 |
+------------------------------------------------------------------+
|                                                                   |
|  +-------------------+     +-----------------------------------------+ |
|  |                   |     |                 SANITY.IO               | |
|  |   AUTHORING       |     |  +----------------------------------+    | |
|  |   (CMS)           |     |  |   Studio (Web UI)              |    | |
|  |                   |     |  |   - Rich text editor          |    | |
|  |  +-----------+    |     |  |   - Asset management           |    | |
|  |  |           |    |     |  |   - Real-time preview           |    | |
|  |  |  Writer   |    |     |  |   - Content modeling            |    | |
|  |  |  Editor   |    |     |  +-----------+------------------+    | |
|  |  |  Admin    |    |                 |                  | |
|  |  +----+------+    |                 |                  | |
|  |       |          |                 v                  | |
|  |       |          +------+---------------------------------+ |
|  |       |                 |   HTTP API / GROQ               | |
|  |       |                 |   (REST + GraphQL)               | |
|  |       v                 |                                  | |
|  |  +-----------------------+    |                                  | |
|  |  |   portfolio.sanity   |    |                                  | |
|  |  |   GROQ Client         |    |                                  | |
|  |  |  (fetch-groq, ...)    |    +----------------------------------+ |
|  |  +-----------+-----------+                                       | |
|  |              |                                          | |
|  +--------------v----------+---------------------------------------+ |
|  |                    SYNC ENGINE                              | |
|  |  +-----------------------+  +-----------------------+            | |
|  |  |   Sync from Sanity    |  |   Transform Data     |            | |
|  |  |   (periodic/on-demand)|  |   (Sanity -> XTDB)     |            | |
|  |  +-----------+-----------+  +-----------+-----------+            | |
|  |              |                         |                  | |
|  |              v                         v                  | |
|  |  +-----------+-----------+  +-----------+-----------+            | |
|  |  |   XTDB Database      |  |   Bitemporal Mapping    |            | |
|  |  |   (Runtime Store)     |  |   (_updatedAt -> valid) |            | |
|  |  +-----------------------+  +-----------------------+            | |
|  +-------------------------------------------------------------+ |
|                                                                   |
|  +-------------------------------------------------------------+ |
|  |                    ELECTRIC SERVER                            | |
|  |  +-----------------------+  +-----------------------+            | |
|  |  |   Query XTDB         |  |   Serve Pages          |            | |
|  |  |   (db/get-posts)     |  |   (Electric RPC)       |            | |
|  |  +-----------+-----------+  +-----------+-----------+            | |
|  |              |                         |                  | |
|  |              v                         v                  | |
|  |  +-----------------------------------------------------+    | |
|  |  |                    BROWSER CLIENT                       |    | |
|  |  |  +------------------------+  +------------------------+ |    | |
|  |  |  |   Blog Component      |  |   Post Component       | |    | |
|  |  |  |   (e/client)          |  |   (e/server queries)   | |    | |
|  |  |  +------------------------+  +------------------------+ |    | |
|  |  +-----------------------------------------------------+    | |
|  +-------------------------------------------------------------+ |
+------------------------------------------------------------------+
```

---

## Implementation Details

### 1. GROQ Client (portfolio.sanity.client)

**File**: `src/portfolio/sanity/client.clj`

The client handles all communication with Sanity's API:

```clojure
(ns portfolio.sanity.client
  "Sanity.io CMS client for content fetching")

;; Configuration from environment
defn get-config []
  {:project-id (or (System/getenv "SANITY_PROJECT_ID") "default-project")
   :dataset (or (System/getenv "SANITY_DATASET") "production")
   :api-version (or (System/getenv "SANITY_API_VERSION") "2024-01-01")
   :token (System/getenv "SANITY_TOKEN")
   :use-cdn true
   :preview false})

;; Base API URL
defn api-url [& [preview?]]
  (let [config (get-config)
        base (if (:preview config)
                (str "https://" (:project-id config) ".api.sanity.io/v" (:api-version config) "/preview")
                (str "https://" (:project-id config) ".api.sanity.io/v" (:api-version config)))]
    (if (:use-cdn config)
      (str "https://cdn.sanity.io/apis/" (:project-id config) "/" (:dataset config) ".data.query/")
      base)))

;; Core GROQ query function
defn fetch-groq [query & {:keys [params preview? token] :or {params {}}}]
  (let [config (get-config)
        url (api-url preview?)
        token (or token (:token config))
        headers {"Content-Type" "application/json"
                 (when token "Authorization" (str "Bearer " token))}
        body (json/write-str {:query query :params params})]
    (-> (js/fetch url #js {:method "POST" :headers headers :body body})
        (.then #(.json %)))))

;; Convenience functions
defn get-all-posts []
  (fetch-groq "*[_type == 'post'] | order(publishedAt desc) {title, slug, excerpt, publishedAt, 'tags': tags[]->value}"))

defn get-post-by-slug [slug & {:keys [preview?]}]
  (fetch-groq "*[slug.current == $slug][0] {...}" :params {:slug slug} :preview? preview?))

defn get-all-authors []
  (fetch-groq "*[_type == 'author'] {name, slug, bio, image}"))

;; Image URL builder
defn image-url [image-ref & {:keys [width height format quality] :or {quality 80}}]
  (let [cdn-url "https://cdn.sanity.io/images"
        project-id (:project-id (get-config))
        dataset (:dataset (get-config))
        [asset-id path] (clojure.string/split image-ref #"-")
        params (cond-> {}
                 width (assoc :w width)
                 height (assoc :h height)
                 format (assoc :fmt format)
                 true (assoc :q quality))]
    (str cdn-url "/" project-id "/" dataset "/" asset-id "/" path "?" (clojure.string/join "&" (map #(str (name (key %)) "=" (val %)) params)))))
```

### 2. Data Transformation

Sanity data needs to be transformed to match XTDB schema:

```clojure
(ns portfolio.sanity.transform
  (:require [clojure.string :as str]))

(defn transform-post [sanity-post]
  {:xt/id (keyword (str "sanity-post-" (:slug sanity-post)))
   :blog/post true
   :post/id (random-uuid)
   :post/title (:title sanity-post)
   :post/slug (:slug sanity-post)
   :post/excerpt (:excerpt sanity-post)
   :post/content (pr-str sanity-post) ;; Store raw Sanity data
   :post/published-at (java.util.Date. (:publishedAt sanity-post))
   :post/updated-at (java.util.Date. (:publishedAt sanity-post))
   :post/tags (set (:tags sanity-post))
   :post/author (:author sanity-post)
   :post/sanity-id (str "sanity-" (:id sanity-post))
   :item/valid-from (java.util.Date. (:publishedAt sanity-post))
   :item/transaction-time (java.util.Date.)})

(defn transform-author [sanity-author]
  {:xt/id (keyword (str "sanity-author-" (:slug sanity-author)))
   :author/name (:name sanity-author)
   :author/slug (:slug sanity-author)
   :author/bio (:bio sanity-author)
   :author/image (:image sanity-author)})
```

### 3. Sync Engine (portfolio.admin.sync_engine)

**File**: `src/portfolio/admin/sync_engine.clj`

Handles synchronization between Sanity and XTDB:

```clojure
(ns portfolio.admin.sync-engine
  (:require [portfolio.sanity.client :as sanity]
            [portfolio.sanity.transform :as transform]
            [portfolio.db.queries :as db]))

;; Full sync of all posts
defn sync-all-posts []
  (let [sanity-posts (sanity/get-all-posts)]
    (doseq [post sanity-posts]
      (let [xtdb-post (transform/transform-post post)]
        (db/submit-tx [:put xtdb-post]))
      (println "Synced post:" (:post/title xtdb-post)))))

;; Sync specific post by slug
defn sync-post [slug]
  (when-let [sanity-post (sanity/get-post-by-slug slug)]
    (let [xtdb-post (transform/transform-post sanity-post)]
      (db/submit-tx [:put xtdb-post])
      (println "Synced post:" slug))))

;; Sync authors
defn sync-authors []
  (let [authors (sanity/get-all-authors)]
    (doseq [author authors]
      (let [xtdb-author (transform/transform-author author)]
        (db/submit-tx [:put xtdb-author])))))

;; Full sync operation
defn sync-all []
  (println "Starting Sanity sync...")
  (sync-authors)
  (sync-all-posts)
  (println "Sanity sync complete"))

;; Scheduled sync (for server-side)
defn start-auto-sync [interval-ms]
  (let [running (atom true)]
    (future
      (while @running
        (try
          (sync-all)
          (catch Exception e
            (println "Sync error:" (.getMessage e))))
        (Thread/sleep interval-ms)))
    running))

;; Manual sync trigger
defn trigger-sync []
  (future (sync-all)))
```

### 4. Bitemporal Mapping

Sanity's timestamps map to XTDB's bitemporal model:

| Sanity Field | XTDB Field | Purpose |
|--------------|------------|---------|
| `_createdAt` | `:item/valid-from` | When content was created |
| `_updatedAt` | `:item/valid-from` | When content was last updated |
| `_createdAt` | `:item/transaction-time` | When first recorded in XTDB |
| `_updatedAt` | `:post/updated-at` | For display purposes |

**Note**: We don't set `:item/valid-to` when syncing from Sanity. Content is archived in Sanity itself, not in XTDB.

---

## Integration Patterns

### 1. Headless Content Management

The portfolio UI **never communicates directly with Sanity at runtime**. All content is served through the Electric server from the local XTDB node.

**Flow**:
```
Browser -> Electric Server -> XTDB Query -> XTDB (cached Sanity data)
```

**Benefits**:
- Consistent query interface (Datalog)
- Bitemporal support
- Offline capability (with service worker)
- No API rate limits
- Faster queries (local vs remote)

### 2. Media Optimization

Sanity's Image Pipeline provides powerful image transformations:

```clojure
;; Original image: 4000x3000px, 5MB
;; Optimized for web:

;; Thumbnail (200px wide, WebP, 75% quality)
(image-url image-ref :width 200 :format "webp" :quality 75)
;; -> https://cdn.sanity.io/images/proj/dataset/asset-id/path?w=200&fmt=webp&q=75

;; Hero image (1600px wide, JPEG, 85% quality)
(image-url image-ref :width 1600 :format "jpg" :quality 85)

;; Square crop (400x400, centered)
(image-url image-ref :width 400 :height 400 :format "webp")
```

**Transformations**:
| Parameter | Values | Description |
|-----------|--------|-------------|
| `w` | number | Width in pixels |
| `h` | number | Height in pixels |
| `fmt` | jpg, png, webp | Output format |
| `q` | 1-100 | Quality (default 75) |
| `fit` | clip, crop, fill, max | Fit mode |
| `crop` | top, bottom, left, right, center | Crop position |
| `bl` | 0-100 | Blur amount |

### 3. Portable Text

Sanity's Portable Text is a JSON-based rich text format. We store it as EDN:

```clojure
;; Sanity Portable Text (JSON)
{"_type": "block", "children": [{"_type": "span", "text": "Hello ", "marks": []}, {"_type": "span", "text": "world", "marks": ["strong"]}]}

;; Stored in XTDB as EDN
{:post/content "[{:type :block :children [{:type :span :text \"Hello \" :marks []} {:type :span :text \"world\" :marks [:strong]}]}]"}

;; Render function
defn render-portable-text [content]
  (let [blocks (when (string? content) (edn/read-string content))]
    (e/div
      (for [block blocks]
        (case (:type block)
          :block (e/p (for [child (:children block)] (render-span child)))
          :image (e/img {:src (:url block) :alt (:alt block)}))))))
```

---

## Motivation

**Problem**:
- Managing long-form blog content directly in a bitemporal database is cumbersome
- XTDB is optimized for structured data, not rich text editing
- Need a world-class editing experience for content authors
- Media asset management is complex to build from scratch

**Solution**: Sanity provides:
- Rich text editing with Portable Text
- Asset management with CDN delivery
- Structured content modeling
- Real-time preview
- Multi-user collaboration
- API-based access

**Benefits**:
| Aspect | Custom Solution | Sanity.io |
|--------|-----------------|----------|
| Authoring UX | Medium | Excellent |
| Rich Text | Hard | Built-in |
| Asset Management | Hard | Built-in |
| Real-time Preview | Hard | Built-in |
| Collaboration | Manual | Built-in |
| Maintenance | High | Low |

---

## Validation

### Sync Reliability

**Test Cases**:
- [ ] Content from Sanity appears in XTDB after sync
- [ ] Updates in Sanity update XTDB records
- [ ] Burs in Sanity are reflected in XTDB
- [ ] Image URLs are correctly transformed

**Test Code**:
```clojure
(ns portfolio.admin.sync-engine-test
  (:require [clojure.test :refer [deftest is]] [portfolio.admin.sync-engine :as sync]))

(deftest test-sanity-sync
  (let [before (db/get-blog-posts)]
    (sync/sync-all-posts)
    (let [after (db/get-blog-posts)]
      (is (> (count after) (count before)) "Should have more posts after sync")
      (is (every? :post/title after) "All posts should have titles"))))
```

### Query Performance

**Targets**:
- GROQ query time: < 200ms
- Transform time: < 10ms per post
- Full sync time: < 5 seconds for 100 posts

### Environment Security

**Security Checklist**:
- [x] API tokens stored in environment variables
- [x] Tokens not committed to git
- [x] Read-only tokens for production
- [x] Write tokens only for sync service
- [ ] Token rotation procedure documented

**Environment Variables**:
```bash
# Required for sync
SANITY_PROJECT_ID=your-project-id
SANITY_DATASET=production
SANITY_TOKEN=your-read-write-token
SANITY_API_VERSION=2024-01-01
SANITY_USE_CDN=true
```

---

## Timeline

| Date | Milestone | Status |
|------|-----------|--------|
| 2024-04-20 | Sanity client implementation | Complete |
| 2024-04-20 | GROQ query functions | Complete |
| 2024-04-20 | Data transformation | Complete |
| 2024-04-20 | Sync engine | Complete |
| 2024-04-20 | Image URL builder | Complete |
| 2024-04-20 | Automated sync task | WIP |
| 2024-04-20 | Image transformation helpers | Planned |
| 2024-04-20 | Portable text renderer | Planned |

---

## Acceptance Criteria

This spec is complete when:

- [x] Sanity client implemented
- [x] GROQ queries working
- [x] Data transformation implemented
- [x] Sync engine working
- [x] Image URL builder implemented
- [ ] Automated sync tested
- [ ] Image transformations verified
- [ ] Error handling implemented
- [ ] Production tokens secured

---

## Related

- **Parent**: `05-backend-architecture.md` (Backend architecture)
- **Depends On**: `02-xtdb-schema.md` (Blog post schema)
- **Reference**: Sanity [Documentation](https://www.sanity.io/docs)
- **Reference**: GROQ [Query Language](https://www.sanity.io/docs/groq)
- **Reference**: Portable Text [Specification](https://portabletext.org/)
