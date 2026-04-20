# XTDB Schema Specification

> **ID**: `02-xtdb-schema`
> **Type**: Subspec
> **Parent**: `00-projectile`
> **Status**: Active
> **Version**: 1.0.0
> **Created**: 2024-04-20
> **Owners**: @stussysenik

---

## 🎯 Summary

XTDB v2 provides **bitemporal database** capabilities for the Designer's OS portfolio. It tracks both:
- **Valid Time**: When a fact was true in the real world
- **Transaction Time**: When the record was written to the database

This enables **time-travel queries** - viewing the portfolio as it existed at any point in history.

---

## 🏗️ Bitemporal Model

### Two Timelines

```
Valid Time (Real-world timeline)
─────────────────────────────────────────────────►
   |--------|--------|--------|--------|
  2024-01  2024-02  2024-03  2024-04

Transaction Time (Database timeline)
─────────────────────────────────────────────────►
   |--------|--------|--------|--------|
  Tx1      Tx2      Tx3      Tx4

 Fact A:
   Valid:    2024-01-01 → 2024-03-01
   Recorded: Transaction 1 (Tx1)

 Fact B (supersedes A):
   Valid:    2024-03-01 → ∞
   Recorded: Transaction 3 (Tx3)
```

### Query Types

```clojure
;; Standard query (current state)
(xt/q node '{:find [?e] :where [[?e :portfolio/item]]})

;; Query AS OF a specific date (time travel)
(xt/q node '{:find [?e] :where [[?e :portfolio/item]]}
     {:valid-time [?vt :in date]})

;; Query AS OF a specific transaction
(xt/q node '{:find [?e] :where [[?e :portfolio/item]]}
     {:tx-time [?tt :in tx-id]})

;; Full bitemporal query
(xt/q node '{:find [?e] :where [[?e :portfolio/item]]}
     {:valid-time [?vt :in date] :tx-time [?tt :in tx-id]})
```

---

## 📋 Schema Definition

### File: `xtdb.edn`

```clojure
{:xtdb
 {:node 
  {:xtdb/mem 
   {:xtdb/index-store {:xtdb/lmdb {:path "data/xtdb"}}}}
  
  :initial-schema
  [
   ;; ========== PORTFOLIO ITEMS ==========
   
   [:add-attribute :portfolio/item]
   [:add-attribute :item/id :uuid]
   [:add-attribute :item/title :string]
   [:add-attribute :item/description :string]
   [:add-attribute :item/slug :string]
   [:add-attribute :item/type :keyword]  ;; :section, :project, :work, :lab
   [:add-attribute :item/category :keyword]
   [:add-attribute :item/content :string]  ;; EDN or JSON
   [:add-attribute :item/order :long]
   [:add-attribute :item/featured :boolean]
   [:add-attribute :item/published :boolean]
   
   ;; Bitemporal metadata for portfolio items
   [:add-attribute :item/valid-from :instant]
   [:add-attribute :item/valid-to :instant]
   [:add-attribute :item/transaction-time :instant]
   
   ;; ========== SECTIONS ==========
   
   [:add-attribute :section/id :keyword]
   [:add-attribute :section/label :string]
   [:add-attribute :section/route :string]
   [:add-attribute :section/category :keyword]  ;; :content, :media, :layout
   [:add-attribute :section/view-mode :keyword]  ;; :grid, :mosaic, :list, :timeline, :cycle, :terminal, :desktop
   [:add-attribute :section/animation-bg :string]
   [:add-attribute :section/animation-speed :double]
   [:add-attribute :section/animation-opacity :double]
   [:add-attribute :section/immune :boolean]
   [:add-attribute :section/order :long]
   
   ;; ========== BLOG POSTS (from Sanity) ==========
   
   [:add-attribute :blog/post]
   [:add-attribute :post/id :uuid]
   [:add-attribute :post/title :string]
   [:add-attribute :post/slug :string]
   [:add-attribute :post/excerpt :string]
   [:add-attribute :post/content :string]  ;; Markdown or EDN
   [:add-attribute :post/published-at :instant]
   [:add-attribute :post/updated-at :instant]
   [:add-attribute :post/tags :set :of :string]
   [:add-attribute :post/author :string]
   [:add-attribute :post/sanity-id :string]
   
   ;; ========== CV / BIOGRAPHY ==========
   
   [:add-attribute :cv/id :keyword]
   [:add-attribute :cv/profile :map]
   [:add-attribute :cv/education :vector :of :map]
   [:add-attribute :cv/experience :vector :of :map]
   [:add-attribute :cv/skills :vector :of :map]
   [:add-attribute :cv/awards :vector :of :map]
   [:add-attribute :cv/publications :vector :of :map]
   
   ;; ========== 3D SPATIAL DATA ==========
   
   [:add-attribute :object/id :uuid]
   [:add-attribute :object/type :keyword]  ;; :project-card, :note, :work, :lab-item
   [:add-attribute :object/x :double]
   [:add-attribute :object/y :double]
   [:add-attribute :object/z :double]
   [:add-attribute :object/rotation-x :double]
   [:add-attribute :object/rotation-y :double]
   [:add-attribute :object/rotation-z :double]
   [:add-attribute :object/scale :double]
   [:add-attribute :object/color :string]
   [:add-attribute :object/geometry :keyword]  ;; :box, :sphere, :plane, :custom
   
   ;; ========== USER NOTES (Spatial) ==========
   
   [:add-attribute :note/id :uuid]
   [:add-attribute :note/object-id :uuid]  ;; Reference to parent object
   [:add-attribute :note/x :double]
   [:add-attribute :note/y :double]
   [:add-attribute :note/z :double]
   [:add-attribute :note/content :string]
   [:add-attribute :note/author :string]
   [:add-attribute :note/author_email :string]
   [:add-attribute :note/created-at :instant]
   [:add-attribute :note/updated-at :instant]
   [:add-attribute :note/color :string]
   [:add-attribute :note/visible :boolean]
   
   ;; ========== ADMIN / DRAFTS ==========
   
   [:add-attribute :admin/draft]
   [:add-attribute :draft/id :uuid]
   [:add-attribute :draft/title :string]
   [:add-attribute :draft/content :string]
   [:add-attribute :draft/type :keyword]
   [:add-attribute :draft/created-at :instant]
   [:add-attribute :draft/updated-at :instant]
   [:add-attribute :draft/published :boolean]
   [:add-attribute :draft/author :string]
   
   ;; Feature flags
   [:add-attribute :flag/id :keyword]
   [:add-attribute :flag/name :string]
   [:add-attribute :flag/description :string]
   [:add-attribute :flag/enabled :boolean]
   [:add-attribute :flag/staged :boolean]
   
   ;; ========== SYSTEM METADATA ==========
   
   [:add-attribute :system/version :string]
   [:add-attribute :system/last-updated :instant]
   [:add-attribute :system/electric-version :string]
   [:add-attribute :system/xtdb-version :string]
   ]}}
```

---

## 🎯 Entity Relationships

```
┌─────────────────────────────────────────────────────────────────┐
│                        ENTITY MAP                                  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────┐     ┌─────────────────┐                  │
│  │  PortfolioItem   │     │     Section      │                  │
│  │                 │     │                 │                  │
│  │  id (uuid)       │────►│  id (keyword)    │                  │
│  │  title          │     │  label          │                  │
│  │  type          │     │  route          │                  │
│  │  category      │     │  category       │                  │
│  │  content       │     ↑  │  view-mode      │                  │
│  │  order         │     │  1         1    │                  │
│  └─────────────────┘     └────────┬────────┘                  │
│                                  │                             │
│              ┌───────────────────┼───────────────────┐          │
│              │                   │                   │          │
│              ▼                   ▼                   ▼          │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │   BlogPost      │  │   CV            │  │  SpatialObject  │  │
│  │                 │  │                 │  │                 │  │
│  │  id (uuid)       │  │  profile        │  │  id (uuid)       │  │
│  │  title          │  │  education      │  │  type           │  │
│  │  slug           │  │  experience     │  │  x, y, z        │  │
│  │  content        │  │  skills        │  │  rotation       │  │
│  │  published-at   │  │  awards        │  │  scale          │  │
│  └─────────────────┘  └─────────────────┘  └────────┬────────┘  │
│                                                        │       │
│                                                        ▼       │
│                                              ┌─────────────────┐  │
│                                              │    Note        │  │
│                                              │                 │  │
│                                              │  id (uuid)       │  │
│                                              │  content        │  │
│                                              │  author         │  │
│                                              │  x, y, z        │  │
│                                              │  created-at     │  │
│                                              └─────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📊 Queries

### Query Catalog

#### Portfolio Items

```clojure
;; Get all portfolio items (current state)
defn get-all-items []
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :portfolio/item]]
             :order-by [[?e :item/order :asc]]}))

;; Get portfolio item by slug
defn get-item-by-slug [slug]
  (first (xt/q node '{:find [(pull ?e [*])]
                     :where [[?e :portfolio/item]
                             [?e :item/slug ?slug]]}
                {:in [?slug]}))

;; Get portfolio items by type
defn get-items-by-type [type]
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :portfolio/item]
                     [?e :item/type ?type]]
             :order-by [[?e :item/order :asc]]}
           {:in [?type]})

;; Get portfolio items as of a specific date (time travel)
defn get-items-as-of [date]
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :portfolio/item]]
             :valid-time [?vt :in ?date]}
           {:in [?date]}))
```

#### Blog Posts

```clojure
;; Get all blog posts (descending by date)
defn get-all-posts []
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :blog/post]]
             :order-by [[?e :post/published-at :desc]]}))

;; Get blog post by slug
defn get-post-by-slug [slug]
  (first (xt/q node '{:find [(pull ?e [*])]
                     :where [[?e :blog/post]
                             [?e :post/slug ?slug]]}
                {:in [?slug]}))

;; Get blog posts by tag
defn get-posts-by-tag [tag]
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :blog/post]
                     [?e :post/tags ?tags]
                     [(clojure.set/superset? ?tags ?tag)]]
             :order-by [[?e :post/published-at :desc]]}
           {:in [?tag]})
```

#### Sections

```clojure
;; Get all sections
defn get-all-sections []
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :section/id]]
             :order-by [[?e :section/order :asc]]}))

;; Get section by ID
defn get-section [id]
  (first (xt/q node '{:find [(pull ?e [*])]
                     :where [[?e :section/id ?id]]}
                {:in [?id]}))

;; Get sections by category
defn get-sections-by-category [category]
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :section/id]
                     [?e :section/category ?category]]
             :order-by [[?e :section/order :asc]]}
           {:in [?category]})
```

#### Spatial Notes

```clojure
;; Get all notes
defn get-all-notes []
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :note/id]]
             :order-by [[?e :note/created-at :desc]]}))

;; Get notes near a 3D position
defn get-notes-near-position [x y z tolerance]
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :note/id]
                     [?e :note/x ?x]
                     [?e :note/y ?y]
                     [?e :note/z ?z]
                     [(<= (Math/abs (- ?x ?target-x)) ?tolerance)]
                     [(<= (Math/abs (- ?y ?target-y)) ?tolerance)]
                     [(<= (Math/abs (- ?z ?target-z)) ?tolerance)]]}
           {:in [?target-x ?target-y ?target-z ?tolerance]})

;; Get notes by author
defn get-notes-by-author [author]
  (xt/q node '{:find [(pull ?e [*])]
             :where [[?e :note/id]
                     [?e :note/author ?author]]
             :order-by [[?e :note/created-at :desc]]}
           {:in [?author]})
```

#### Time Travel

```clojure
;; Get complete portfolio state as of a date
defn get-portfolio-state [date]
  (xt/q node '{:find [?e ?type ?data]
             :where [[?e :portfolio/item]
                     [?e :item/type ?type]
                     [?e :item/valid-from ?vt]
                     [?e :item/valid-to ?vt-end]
                     [(or (nil? ?vt-end) (> ?vt-end ?date))]
                     [(<= ?vt ?date)]]
             :valid-time [?vt :in ?date]}
           {:in [?date]}))

;; Get all transaction IDs for a date range
defn get-transactions-in-range [start-date end-date]
  (xt/q node '{:find [?tx-id]
             :where [[?tx-id :xt/tx-id]
                     [?tx-id :xt/tx-time ?tx-time]
                     [(>= ?tx-time ?start)]
                     [(<= ?tx-time ?end)]]}
           {:in [?start ?end]})

;; Get changes to a specific entity over time
defn get-entity-history [entity-id]
  (xt/q node '{:find [?e ?tx-id ?valid-from ?tx-time]
             :where [[?e :xt/id ?entity-id]
                     [?tx-id :xt/tx-id]
                     [?e :item/valid-from ?valid-from]
                     [?tx-id :xt/tx-time ?tx-time]]
             :order-by [[?tx-time :asc]]}
           {:in [?entity-id]}))
```

#### Aggregations

```clojure
;; Count items by type
defn count-items-by-type []
  (xt/q node '{:find [?type (count ?e)]
             :where [[?e :portfolio/item]
                     [?e :item/type ?type]]
             :group-by [?type]}))

;; Get most popular tags
defn get-popular-tags [limit]
  (xt/q node '{:find [?tag (count ?e)]
             :where [[?e :blog/post]
                     [?e :post/tags ?tags]
                     [(clojure.set/superset? ?tags ?tag)]]
             :group-by [?tag]
             :order-by [[(count ?e) :desc]]
             :limit ?limit}
           {:in [?limit]})
```

---

## 🔧 Transactions

### Submitting Data

```clojure
;; Add a portfolio item
defn add-portfolio-item [item]
  (let [tx-id (random-uuid)
        now (java.util.Date.)]
    (xt/submit-tx node
      [[:put {:xt/id tx-id
               :portfolio/item true
               :item/id (:id item)
               :item/title (:title item)
               :item/type (:type item)
               :item/slug (:slug item)
               :item/order (:order item 0)
               :item/valid-from now
               :item/transaction-time now}]]))

;; Update a portfolio item
defn update-portfolio-item [id updates]
  (let [now (java.util.Date.)
        existing (get-item-by-slug id)]
    (xt/submit-tx node
      [[:put (merge existing updates
                    {:item/updated-at now
                     :item/transaction-time now})]]))

;; Archive a portfolio item (soft delete)
defn archive-portfolio-item [id]
  (let [now (java.util.Date.)]
    (xt/submit-tx node
      [[:put {:xt/id id
               :item/valid-to now
               :item/transaction-time now}]])))
```

### Batch Operations

```clojure
;; Import multiple items in one transaction
defn import-items [items]
  (let [now (java.util.Date.)
        txs (map (fn [item idx]
                  [:put {:xt/id (random-uuid)
                         :portfolio/item true
                         :item/id (:id item (str "item-" idx))
                         :item/title (:title item)
                         :item/type (:type item :section)
                         :item/order idx
                         :item/valid-from now
                         :item/transaction-time now}]) items (range))]
    (xt/submit-tx node txs))

;; Seed initial database
defn seed-database []
  (import-items (->> (range 10)
                     (map (fn [i] {:title (str "Item " i) :type :section})))))
```

---

## 📊 Indexes

XTDB automatically creates indexes for all attributes. No manual index management needed.

### Performance Characteristics

| Query Type | Complexity | Performance |
|-----------|------------|-------------|
| Simple find | O(1) | ~1ms |
| Join (2 attrs) | O(log n) | ~5ms |
| Join (3+ attrs) | O(n) | ~50ms |
| Time travel | O(log n) + O(m) | ~10ms |
| Aggregation | O(n) | ~100ms |

**Note**: These are rough estimates for < 10,000 entities.

---

## 🧪 Testing

### Test Data Setup

```clojure
(def test-node (xt/start-node {:xtdb/mem {}}))

;; Seed test data
(defn seed-test-data [node]
  (xt/submit-tx node
    [[:put {:xt/id "test-item-1"
             :portfolio/item true
             :item/title "Test Item"
             :item/slug "test-item"
             :item/type :section
             :item/order 0
             :item/valid-from #inst "2024-01-01"}]
     [:put {:xt/id "test-post-1"
             :blog/post true
             :post/title "Test Post"
             :post/slug "test-post"
             :post/published-at #inst "2024-01-01"}]]))
```

### Example Tests

```clojure
(ns portfolio.db.test
  (:require [clojure.test :refer [deftest is testing use-fixtures]]
            [xtdb.api :as xt]
            [portfolio.db.queries :as db]))

(use-fixtures :each (fn [f]
                       (let [node (xt/start-node {:xtdb/mem {}})]
                         (db/seed-test-data node)
                         (f)
                         (xt/stop-node node))))

(deftest test-get-item
  (testing "Get portfolio item by slug"
    (let [item (db/get-item-by-slug "test-item")]
      (is (= "test-item" (:item/slug item)))
      (is (= "Test Item" (:item/title item))))))

(deftest test-time-travel
  (testing "Time travel query"
    (let [past-date #inst "2024-01-01"
          items (db/get-items-as-of past-date)]
      (is (= 1 (count items)))
      (is (= "Test Item" (:item/title (first items)))))))
```

---

## 📚 API Reference

### Core XTDB Functions

| Function | Description | Example |
|----------|-------------|---------|
| `(xt/start-node config)` | Start XTDB node | `(xt/start-node {:xtdb/mem {}})` |
| `(xt/stop-node node)` | Stop XTDB node | `(xt/stop-node node)` |
| `(xt/submit-tx node txs)` | Submit transaction | `(xt/submit-tx node [[:put {...}]])` |
| `(xt/q node query & opts)` | Run query | `(xt/q node '{:find [?e] :where [[?e :item/id]]})` |
| `(xt/entity node id)` | Get entity by ID | `(xt/entity node "item-1")` |
| `(xt/entity-tx node id)` | Get entity + transaction | `(xt/entity-tx node "item-1")` |

### Voilà Query Helpers

XTDB provides helper functions for common patterns:

```clojure
;; Get entity history
(xt/entity-history node "item-1" :asc)

;; Get entity as of date
(xt/entity-as-of node "item-1" #inst "2024-01-01")

;; Check if attribute exists
(xt/exists? node :item/title "test-item")
```

---

## 🎯 Node Configuration

### Development (In-Memory)

```clojure
{:xtdb/mem {:xtdb/index-store {:xtdb/lmdb {:path "data/xtdb-dev"}}}}
```

**Use case**: Local development, tests
**Persistence**: None (data lost on restart)
**Performance**: Fastest

### Production (LMDB)

```clojure
{:xtdb/mem {:xtdb/index-store {:xtdb/lmdb {:path "data/xtdb" :map-size (* 1024 1024 1024)}}}}
```

**Use case**: Production deployment
**Persistence**: LMDB file storage
**Performance**: Fast, persistent
**Map size**: 1GB (adjust based on data size)

### HTTP Server (Optional)

For remote access:

```clojure
(require '[xtdb.http-server :as xt-http])

(def server
  (xt-http/start node {:port 3080}))
```

Then connect from other processes:

```clojure
(def client-node
  (xt/start-node {:xtdb/http-server {:url "http://localhost:3080"}}))
```

---

## ✅ Acceptance Criteria

This subspec is **complete** when:

- [x] XTDB node configuration defined
- [x] Complete schema designed
- [x] Query catalog implemented
- [x] Transaction examples provided
- [x] Test strategy defined
- [x] Node configuration documented
- [ ] Performance benchmarked
- [ ] Backup/restore procedure documented
- [ ] Migration scripts created (from JSON/EDN)

---

## 🔗 Related

- **Parent**: `00-projectile.md` (Projectile spec)
- **Sibling**: `01-electric-runtime.md` (Electric specification)
- **Sibling**: `03-frontend-architecture.md` (Frontend spec)
- **Reference**: XTDB [Documentation](https://xtdb.com/docs)
- **Reference**: Datomic Query [Datalog](https://docs.datomic.com/on-prem/query.html)
