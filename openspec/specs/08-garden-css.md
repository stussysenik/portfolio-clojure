# Specification: Garden CSS (Programmatic Styling)

> **ID**: `08-garden-css`
> **Type**: Presentation
> **Status**: Draft
> **Author**: @me
> **Parent Spec**: `03-frontend-architecture`
> **Related Files**: `src/portfolio/styles/theme.clj`

---

## 🎯 Summary

This specification defines the use of **Garden** for programmatic CSS generation, allowing the portfolio's visual style to be managed as Clojure data.

---

## 🏗️ Architecture

Styles are defined using Garden's DSL, which transforms Clojure data structures into standard CSS strings.

### 1. Theme Management (`portfolio.styles.theme`)

- **Base Styles**: Definitions for body, typography, and global resets.
- **Utility Classes**: Garden-based equivalents for common Tailwind-like utilities (e.g., `.text-white`, `.p-4`).
- **Reactive Themes**: Colors and spacing can be managed via atoms, allowing for live theme switching or dynamic adjustments based on user interaction or time of day.

### 2. Compilation and Delivery

- **Build-time**: Static CSS can be generated during the build process for performance.
- **Runtime**: Dynamic styles can be injected into the DOM at runtime if needed for complex reactive effects.

---

## 🔧 Technical Components

### Garden Definition

```clojure
(defstyles base
  [:body {:background-color "#0a0a0a" :color "#ffffff"}]
  [:.hero {:padding (px 32)}])
```

### Integration with Electric

Electric components use standard `:class` attributes that correspond to Garden-generated classes.

```clojure
(e/div {:class "hero"} ...)
```

---

## 📋 Integration Patterns

### 1. Data-Driven Styling
Since styles are just data, they can be manipulated using standard Clojure functions (`merge`, `update`, `assoc`). This enables complex conditional styling without the need for CSS-in-JS libraries with heavy runtime overhead.

### 2. Semantic Tokenization
The theme uses a centralized set of tokens for colors, spacing, and typography to ensure consistency across the application.

---

## ✅ Motivation

**Problem**: Traditional CSS or even Tailwind can become difficult to manage when deep programmatic control or dynamic theme generation is required.

**Solution**: Garden allows us to treat CSS as a first-class citizen in our Clojure codebase, leveraging the full power of the language to manage the application's visual system.

---

## 🧪 Validation

- **CSS Correctness**: Verify generated CSS is valid and recognized by browsers.
- **Performance**: Ensure no runtime overhead for static styles.
- **Responsiveness**: Test media queries and fluid layouts.

---

## 📅 Timeline

- [x] Initial Garden theme setup
- [x] Base utility classes
- [ ] Integration with dark/light mode toggle
- [ ] Programmatic animation definitions
