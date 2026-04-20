# Specification: WebAssembly Integration

> **ID**: `06-wasm-integration`
> **Type**: Integration
> **Status**: Draft
> **Author**: @me
> **Parent Spec**: `03-frontend-architecture`
> **Related Files**: `src/portfolio/wasm/loader.clj`, `wasm/`

---

## 🎯 Summary

This specification defines the strategy for integrating **WebAssembly (WASM)** modules into the portfolio, specifically focusing on high-performance compute tasks written in **Ada** and **Fortran**.

---

## 🏗️ Architecture

WASM integration is managed on the client-side within the Electric runtime, allowing for native-speed execution of legacy or high-performance algorithms directly in the browser.

### 1. Source Organization

- `wasm/ada/`: Source files for Ada modules (compiled via GNAT/gnat2wasm).
- `wasm/fortran/`: Source files for Fortran modules (compiled via Emscripten/flang).
- `resources/public/wasm/`: Compiled `.wasm` binaries served by the web server.

### 2. Module Loader (`portfolio.wasm.loader`)

The loader manages the asynchronous fetching, compilation, and instantiation of WASM modules.

- **Asynchronous Loading**: Uses `js/fetch` and `js/WebAssembly.instantiate`.
- **Registry**: Maintains an atom of loaded module exports for reactive access.
- **Lifecycle**: Initialization happens during the initial client-side bootstrap.

---

## 🔧 Technical Components

### Loading Pattern

```clojure
(defn load-wasm [url module-name]
  (-> (js/fetch url)
      (.then #(.arrayBuffer %))
      (.then #(js/WebAssembly.instantiate %))
      (.then (fn [result]
               (swap! wasm-modules assoc module-name (.-exports result))))))
```

### Usage in Electric

```clojure
(e/client
  (let [compute (get-wasm "physics")]
    (e/div (str "Result: " (.calculate compute 100)))))
```

---

## 📋 Integration Patterns

### 1. Reactive Compute
WASM exports can be wrapped in Electric reactive nodes. When input state changes, the WASM function is re-executed at native speed, and the UI updates instantly.

### 2. Memory Management
Large data transfers between ClojureScript and WASM should utilize `SharedArrayBuffer` or direct memory access to avoid serialization overhead.

---

## ✅ Motivation

**Problem**: JavaScript/ClojureScript may lack the performance required for complex physics simulations or legacy mathematical models.

**Solution**: Using WASM allows the portfolio to leverage highly optimized code from Ada and Fortran, providing "Desktop-class" performance in a web environment.

---

## 🧪 Validation

- **Binary Integrity**: Verify `.wasm` files load correctly across different browsers.
- **Performance Benchmarks**: Compare WASM compute speed vs. pure JS implementation.
- **Memory Safety**: Ensure no memory leaks occur during frequent WASM calls.

---

## 📅 Timeline

- [x] Initial WASM loader implementation
- [ ] Sample Ada module compilation
- [ ] Sample Fortran module compilation
- [ ] Integration with Three.js physics
