# Specification: Garden CSS (Programmatic Styling)

> **ID**: `08-garden-css`
> **Type**: Presentation
> **Status**: Implemented
> **Author**: @stussysenik
> **Parent Spec**: `03-frontend-architecture`
> **Related Files**: `src/portfolio/styles/theme.clj`

---

## Summary

This specification defines the use of **Garden** for programmatic CSS generation alongside Tailwind, allowing shared visual tokens and a few composed classes to be managed as **Clojure data structures**.

The delivered implementation writes `resources/public/garden.css` from `src/portfolio/styles/theme.clj` and serves it beside the Tailwind build output in `resources/public/css/main.css`.

---

## Architecture

Styles are defined using Garden's DSL, which transforms Clojure data into standard CSS. The approach enables **data-driven styling** where styles can be manipulated using standard Clojure functions.

```
+------------------------------------------------------------------+
|                    GARDEN CSS ARCHITECTURE                          |
+------------------------------------------------------------------+
|                                                                   |
|  +-------------------------------------------------------------+ |
|  |                 portfolio.styles.theme                        | |
|  |                                                                  | |
|  |  +------------------------+  +------------------------+         | |
|  |  |    Base Styles        |  |   Utility Classes      |         | |
|  |  |    (body, links, ...) |  |   (.text-white, .p-4) |         | |
|  |  +-----------+------------+  +-----------+------------+         | |
|  |              |                         |                  | |
|  |              v                         v                  | |
|  |  +---------------------+  +---------------------+           | |
|  |  |   CSS Generation    |  |   Tailwind Compat    |           | |
|  |  |   (defstyles macro) |  |   (optional)         |           | |
|  |  +-----------+-----------+  +-----------+-----------+           | |
|  |              |                         |                  | |
|  |              +-------------------------+------------------+         | |
|  |                                    v                          | |
|  |  +-----------------------------------------------------+    | |
|  |  |              Generated CSS String                   |    | |
|  |  |  "body { background-color: #0a0a0a; ... }"               |    | |
|  |  +-----------------------------------------------------+    | |
|  +-------------------------------------------------------------+ |
|                            |                                          |
|                            v                                          |
|  +-------------------------------------------------------------+ |
|  |                    CSS DELIVERY                              | |
|  |                                                                  | |
|  |  Option 1: Static CSS File (Production)                        | |
|  |    - Compiled at build time                                  | |
|  |    - Best performance                                        | |
|  |    - File: resources/public/garden.css                        | |
|  |                                                                  | |
|  |  Option 2: Runtime Injection (Development)                     | |
|  |    - Generated on demand                                       | |
|  |    - Hot reload support                                         | |
|  +-------------------------------------------------------------+ |
+------------------------------------------------------------------+
```

---

## Implementation Details

### 1. Theme Management (portfolio.styles.theme)

**File**: `src/portfolio/styles/theme.clj`

The theme namespace defines all styles using Garden's `defstyles` macro:

```clojure
(ns portfolio.styles.theme
  (:require [garden.def :refer [defstyles))
            [garden.stylesheet :refer [at-media]]
            [garden.units :refer [px em rem percent]]))

;; Tailwind-like utility classes
(deftheme base
  ;; Global reset
  [:#_* {:box-sizing :border-box}]
  
  ;; Base body styles
  [:body {:background-color "#0a0a0a"
          :color "#ffffff"
          :font-family "-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif"
          :margin 0
          :padding 0
          :min-height "100vh"}]
  
  ;; Typography utilities
  [:.text-white {:color "#ffffff"}]
  [:.text-gray-400 {:color "#9ca3af"}]
  [:.text-blue-400 {:color "#60a5fa"}]
  [:.font-mono {:font-family "'SF Mono', Monaco, monospace"}]
  [:.font-black {:font-weight 900}]
  [:.uppercase {:text-transform :uppercase :letter-spacing (em 0.1)}]
  [:.tracking-widest {:letter-spacing (em 0.2)}]
  
  ;; Background utilities
  [:.bg-gray-900 {:background-color "#111827"}]
  [:.bg-gray-800 {:background-color "#1f2937"}]
  [:.bg-blue-500 {:background-color "#3b82f6"}]
  [:.bg-designer-gray {:background-color "#1a1a1a"}]
  
  ;; Spacing utilities
  [:.p-4 {:padding (px 16)}]
  [:.p-8 {:padding (px 32)}]
  [:.p-16 {:padding (px 64)}]
  [:.pt-4 {:padding-top (px 16)}]
  [:.pt-8 {:padding-top (px 32)}]
  [:.pt-16 {:padding-top (px 64)}]
  [:.pb-4 {:padding-bottom (px 16)}]
  [:.mb-4 {:margin-bottom (px 16)}]
  [:.mb-8 {:margin-bottom (px 32)}]
  [:.mt-4 {:margin-top (px 16)}]
  [:.mt-8 {:margin-top (px 32)}]
  
  ;; Layout utilities
  [:.grid {:display :grid}]
  [:.flex {:display :flex}]
  [:.items-center {:align-items :center}]
  [:.justify-center {:justify-content :center}]
  [:.justify-between {:justify-content :space-between}]
  [:.gap-4 > * + * {:margin-left (px 16)}]
  [:.gap-8 > * + * {:margin-left (px 32)}]
  
  ;; Border utilities
  [:.rounded {:border-radius (px 4)}]
  [:.rounded-lg {:border-radius (px 8)}]
  [:.border {:border-width (px 1) :border-style :solid}]
  [:.border-white/10 {:border-color "rgba(255, 255, 255, 0.1)"}]
  [:.border-white/20 {:border-color "rgba(255, 255, 255, 0.2)"}]
  [:.border-white/50 {:border-color "rgba(255, 255, 255, 0.5)"}]
  
  ;; Transition utilities
  [:.transition-colors {:transition "color 0.2s ease"}]
  [:.transition-all {:transition "all 0.2s ease"}]
  
  ;; Link styles
  [:a {:color "#60a5fa" :text-decoration :none}
   [:&:hover {:color "#93c5fd"}]]
  
  ;; Custom portfolio styles
  [:.designer-gray {:background-color "#111111"}]
  [:.hero-section {:min-height "80vh" :display :flex :flex-direction :column :justify-content :center}]
  
  ;; Responsive styles
  (at-media {:max-width "768px"}
    [:.md:p-8 {:padding (px 16)}]
    [:.md:text-2xl {:font-size (px 24)}])))
```

### 2. Electric Configuration

Garden CSS generation is configured in `electric.edn`:

```clojure
{:electric
 {:app-name "portfolio"
  :build-targets [:browser :server]
  :static-path "resources/public"
  
  :garden
  {:output-to "resources/public/garden.css"}}}
```

### 3. Usage in Components

Electric components use Garden-generated classes via `:class` attribute:

```clojure
(e/client
  (e/div {:class "bg-designer-gray p-8 rounded-lg border border-white/10"}
    (e/h1 {:class "text-white text-3xl font-black uppercase mb-8"} "Hello")
    (e/p {:class "text-gray-400 mt-4"} "Welcome to the portfolio")))
```

---

## Integration Patterns

### 1. Data-Driven Styling

Since styles are just data, they can be manipulated using standard Clojure functions:

```clojure
;; Merge styles conditionally
defn button-style [variant size]
  (merge 
    (case variant
      :primary {:background-color "#3b82f6" :color "white"}
      :secondary {:background-color "#1f2937" :color "white"}
      :outline {:background-color "transparent" :border "1px solid #3b82f6"})
    (case size
      :sm {:padding "8px 16px" :font-size "12px"}
      :md {:padding "12px 24px" :font-size "14px"}
      :lg {:padding "16px 32px" :font-size "16px"})))

;; Usage with Garden
(defstyles button
  [:.btn (button-style :primary :md)]
  [:.btn:hover {:opacity 0.9}])]
```

### 2. Semantic Tokenization

Centralized design tokens for consistency:

```clojure
(def color-tokens
  {:primary "#3b82f6"
   :secondary "#60a5fa"
   :background "#0a0a0a"
   :surface "#111111"
   :text "#ffffff"
   :text-muted "#9ca3af"})

(def spacing-tokens
  {:xs (px 4)
   :sm (px 8)
   :md (px 16)
   :lg (px 32)
   :xl (px 64)})

(defstyles tokens
  [:.text-primary {:color (:text color-tokens)}]
  [:.text-secondary {:color (:text-muted color-tokens)}]
  [:.p-xs {:padding (:xs spacing-tokens)}]
  [:.p-sm {:padding (:sm spacing-tokens)}])
```

### 3. Dynamic Themes

Support for live theme switching with reactive atoms:

```clojure
(def current-theme (e/atom :dark))

defn get-theme-styles [theme]
  (case theme
    :dark {:background "#0a0a0a" :text "#ffffff"}
    :light {:background "#ffffff" :text "#0a0a0a"}))

(e/client
  (let [styles (e/watch current-theme)]
    (e/div {:style (get-theme-styles @styles)} ...)))
```

### 4. Tailwind Compatibility

Garden classes can mirror Tailwind's utility-first approach:

| Tailwind | Garden Equivalent |
|----------|-------------------|
| `text-white` | `.text-white` |
| `p-4` | `.p-4` |
| `bg-gray-900` | `.bg-gray-900` |
| `rounded-lg` | `.rounded-lg` |
| `flex items-center` | `.flex.items-center` |
| `gap-4` | `.gap-4` |

---

## Motivation

**Problem**: 
- Traditional CSS can become difficult to manage at scale
- Cascading and specificity create unpredictable behavior
- No programmatic control over styles
- Difficult to share/enerate styles dynamically
- Dead code elimination is hard

**Solution**: Garden allows us to:
- Treat CSS as a first-class citizen in Clojure
- Leverage full power of Clojure for style management
- Generate styles programmatically
- Compose styles using standard Clojure functions
- Eliminate dead code through code analysis

**Benefits**:
| Aspect | Traditional CSS | Garden CSS |
|--------|---------------|------------|
| Maintainability | Medium | High |
| Reusability | Medium | High |
| Dynamic Styling | Difficult | Easy |
| Dead Code | Hard to detect | Easy to detect |
| Tooling | CSS-specific | Clojure ecosystem |

---

## Validation

### CSS Correctness

**Test Cases**:
- [ ] Generated CSS is valid
- [ ] All selectors work as expected
- [ ] Media queries trigger correctly
- [ ] Pseudo-classes work (`:hover`, `:focus`, etc.)
- [ ] Keyframes for animations work

**Testing Approach**:
```clojure
(ns portfolio.styles.theme-test
  (:require [clojure.test :refer [deftest is]] [portfolio.styles.theme :as theme]))

(deftest test-theme-generation
  (let [css (garden.core/css theme/base)]
    (is (string? css) "CSS should be a string")
    (is (.includes css "body") "Should include body selector")
    (is (.includes css "#0a0a0a") "Should include dark background")))
```

### Performance

**Build-time generation**:
- CSS generation: < 10ms for typical stylesheet
- No runtime overhead (static CSS)

**Runtime generation** (if used):
- Minimal performance impact
- Can be cached with `memoize`

**Target**: CSS generation should not impact page load time

### Responsiveness

**Test Cases**:
- [ ] Media queries work on mobile devices
- [ ] Fluid layouts work at all screen sizes
- [ ] Touch targets are appropriately sized

---

## Timeline

| Date | Milestone | Status |
|------|-----------|--------|
| 2024-04-20 | Initial Garden theme setup | Complete |
| 2024-04-20 | Base utility classes | Complete |
| 2024-04-20 | Custom portfolio styles | Complete |
| 2024-04-20 | Integration with Electric | Complete |
| 2024-04-20 | Dark/light mode toggle | Planned |
| 2024-04-20 | Programmatic animation definitions | Planned |

---

## Acceptance Criteria

This spec is complete when:

- [x] Garden theme setup implemented
- [x] Base utility classes defined
- [x] Tailwind-like utilities available
- [x] Custom portfolio styles defined
- [x] Integration with Electric working
- [x] CSS builds correctly
- [ ] Dark/light mode toggle implemented
- [ ] Programmatic animation working
- [ ] All components use Garden classes
- [ ] No inline styles in components

---

## Related

- **Parent**: `03-frontend-architecture.md` (Frontend architecture)
- **Reference**: Garden [Documentation](https://github.com/noprompt/garden)
- **Reference**: Garden [API Reference](https://github.com/noprompt/garden/wiki)
- **Related**: Tailwind CSS [Documentation](https://tailwindcss.com/docs) (for utility class inspiration)
