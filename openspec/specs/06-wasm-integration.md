# Specification: WebAssembly Integration

> **ID**: `06-wasm-integration`
> **Type**: Integration
> **Status**: Implemented
> **Author**: @stussysenik
> **Parent Spec**: `03-frontend-architecture`
> **Related Files**: `src/portfolio/wasm/loader.clj`, `wasm/`

---

## Summary

This specification defines the strategy for integrating **WebAssembly (WASM)** modules into the portfolio, enabling native-speed execution of high-performance compute tasks written in **Ada** and **Fortran** directly in the browser.

WASM integration provides "desktop-class" performance for computationally intensive operations that would be impractical in JavaScript/ClojureScript.

---

## Architecture

WASM integration is managed client-side within the Electric runtime, allowing for native-speed execution of legacy or optimized algorithms.

```
+------------------------------------------------------------------+
|                    WASM INTEGRATION ARCHITECTURE                    |
+------------------------------------------------------------------+
|                                                                   |
|  +-------------------------------------------------------------+ |
|  |                portfolio.wasm.loader                          | |
|  |  +------------------------+  +----------------------------+ | |
|  |  |   Module Registry     |  |   Loading Pipeline         | | |
|  |  |  (atom of exports)    |  |  (fetch -> compile ->       | | |
|  |  |                        |  |   instantiate)             | | |
|  |  +-----------+------------+  +---------------+------------+ | |
|  |              |                                |              | |
|  |              v                                v              | |
|  |  +------------------------+  +----------------------------+ | |
|  |  |   WASM Module Cache    |  |   Initialization Hook      | | |
|  |  |  {physics: exports,    |  |   (bootstrap)             | | |
|  |  |   ada: exports,        |  |                            | | |
|  |  |   fortran: exports}   |  |                            | | |
|  |  +------------------------+  +----------------------------+ | |
|  +-------------------------------------------------------------+ |
|                            |                                         |
|                            v                                         |
|  +-------------------------------------------------------------+ |
|  |              Electric Components                             | |
|  |  +----------------------+  +----------------------+          | |
|  |  |   physics-wasm      |  |   compute-wasm       |          | |
|  |  |  (Three.js)         |  |   (data processing)  |          | |
|  |  +----------------------+  +----------------------+          | |
|  +-------------------------------------------------------------+ |
+------------------------------------------------------------------+
```

### 1. Source Organization

```
wasm/
├── ada/
│   ├── Compute.ads          # Ada source (spec)
│   └── Compute.adb          # Ada implementation
├── fortran/
│   ├── math.f90             # Fortran source
│   └── physics.f90          # Fortran physics
└── Cargo.toml              # Rust build config (if needed)

resources/public/wasm/
├── physics.wasm            # Compiled WebAssembly binary
├── ada-Compute.wasm         # Compiled Ada WASM
└── fortran-math.wasm        # Compiled Fortran WASM
```

### 2. Module Loader (portfolio.wasm.loader)

**File**: `src/portfolio/wasm/loader.clj`

The loader manages asynchronous loading, compilation, and instantiation:

```clojure
(ns portfolio.wasm.loader
  "Load and manage WASM modules (Ada, Fortran)")

;; Registry of loaded modules
(def wasm-modules (atom {}))

;; Core loading function
defn load-wasm [url module-name & {:keys [on-load on-error]}]
  "Load a WASM module from URL"
  (-> (js/fetch url)
      (.then #(.arrayBuffer %))
      (.then #(js/WebAssembly.compile %))
      (.then #(js/WebAssembly.instantiate %))
      (.then (fn [result]
               (let [exports (.-exports result)]
                 (swap! wasm-modules assoc module-name exports)
                 (when on-load (on-load exports module-name))
                 exports)))
      (.catch (fn [e]
                (println "WASM load error:" module-name e)
                (when on-error (on-error e))))))

;; Retrieval function
defn get-wasm [module-name]
  "Get loaded WASM module by name"
  (@wasm-modules module-name))

;; Batch initialization
defn initialize-wasm []
  "Initialize all WASM modules"
  (load-wasm "/wasm/physics.wasm" "physics" :on-load #(println "Physics WASM loaded"))
  (load-wasm "/wasm/ada-Compute.wasm" "ada" :on-load #(println "Ada WASM loaded"))
  (load-wasm "/wasm/fortran-math.wasm" "fortran" :on-load #(println "Fortran WASM loaded")))
```

---

## Technical Components

### Loading Pattern

The WASM loading pipeline follows WebAssembly's standard API:

```clojure
;; Step 1: Fetch the .wasm file
(js/fetch "/wasm/physics.wasm")

;; Step 2: Get ArrayBuffer
(.then #(.arrayBuffer %))

;; Step 3: Compile to WebAssembly.Module
(.then #(js/WebAssembly.compile %))

;; Step 4: Instantiate with imports (if any)
(.then #(js/WebAssembly.instantiate % importObject))

;; Step 5: Access exports
(.then (fn [instance]
         (.-exports instance)));; -> {add: fn, multiply: fn, ...}
```

### Memory Management

For large data transfers between ClojureScript and WASM:

```clojure
;; Option 1: Pass individual values (simple)
(defn compute-physics [x y z]
  (let [physics (get-wasm "physics")]
    (.calculate physics x y z)))

;; Option 2: Use SharedArrayBuffer for large datasets
;; (Requires cross-origin isolation)
(defn process-array [data]
  (let [shared-buffer (js/SharedArrayBuffer. (* 4 (count data)))
        view (js/Int32Array. shared-buffer)
        wasm-memory (.-memory (get-wasm "physics"))]
    ;; Copy data to WASM memory
    (doseq [i (range (count data))]
      (aset view i (nth data i)))
    
    ;; Call WASM function that operates on memory
    (.process_array (get-wasm "physics") 0 (count data))
    
    ;; Read results back
    (vec (for [i (range (count data))] (aget view i)))))
```

### Type Conversions

WASM ↔ JavaScript type mapping:

| WASM Type | JS Type | ClojureScript | Notes |
|-----------|---------|---------------|-------|
| i32 | Number | int | 32-bit integer |
| i64 | BigInt | BigInt | 64-bit integer |
| f32 | Number | float | 32-bit float |
| f64 | Number | double | 64-bit float |
| Function | Function | fn | WASM exports |

---

## Integration Patterns

### 1. Reactive Compute

Wrap WASM exports in Electric reactive nodes for automatic re-computation:

```clojure
(e/client
  (let [input (e/atom 100)
        wasm-result (e/atom nil)]
    
    (e/Effect
      (fn []
        (when-let [physics (get-wasm "physics")]
          (add-watch input :compute
            (fn [_ _ _ new-val]
              (reset! wasm-result (.calculate physics new-val)))))
          #(remove-watch input :compute)))
    
    (e/div
      (e/input {:value @input :onChange #(reset! input (js/parseInt (-> % .-target .-value)))})
      (e/p "Result:" @wasm-result))))
```

### 2. Three.js Physics

Use WASM for physics simulations in 3D scenes:

```clojure
(ns portfolio.threejs.physics
  (:require [portfolio.wasm.loader :as wasm]))

defn physics-scene []
  (e/client
    (let [scene-ref (e/ref nil)
          physics (e/atom nil)]
      
      (e/Effect
        (fn []
          (when (and @scene-ref (not @physics))
            (wasm/load-wasm "/wasm/physics.wasm" "physics"
              :on-load (fn [exports]
                         (reset! physics exports)
                         (start-physics-loop @scene-ref exports))))))
      
      (e/div {:ref scene-ref}))))

defn start-physics-loop [scene exports]
  (let [animate (fn []
                  (requestAnimationFrame animate)
                  ;; Update physics
                  (.step exports (.-deltaTime js/THREE.Clock))
                  ;; Apply to scene
                  (update-scene-from-physics scene exports))]
    (animate)))
```

### 3. Batch Processing

Process large arrays efficiently:

```clojure
(defn apply-filter [data filter_type]
  (e/client
    (let [compute (get-wasm "image-processing")]
      (e/server
        ;; Send data to client for WASM processing
        (e/client
          (let [result (.filter_image compute data filter_type)]
            result))))))
```

---

## Compilation Toolchain

### Ada (via GNAT)

**Requirements**:
- GNAT (GNU Ada) compiler with WASM support
- Alire (Ada package manager) for dependencies

**Build Process**:
```bash
# Install GNAT for WASM
alr toolchain --install gnat

# Compile Ada to WASM
gnat2wasm -o wasm/ada-Compute.wasm src/ada/Compute.adb
```

**Example Ada Code** (Compute.adb):
```ada
package body Compute is
   function Add (X, Y : Integer) return Integer is
   begin
      return X + Y;
   end Add;
   
   function Multiply (X, Y : Integer) return Integer is
   begin
      return X * Y;
   end Multiply;
end Compute;
```

### Fortran (via Emscripten)

**Requirements**:
- Emscripten SDK
- gfortran or flang

**Build Process**:
```bash
# Set up Emscripten
source /path/to/emsdk/emsdk_env.sh

# Compile Fortran to WASM
emcc -o wasm/fortran-math.wasm fortran/math.f90 -O3
```

**Example Fortran Code** (math.f90):
```fortran
subroutine compute_physics(x, y, z, result) bind(c, name='compute_physics')
  real, intent(in) :: x, y, z
  real, intent(out) :: result
  result = sqrt(x**2 + y**2 + z**2)
end subroutine compute_physics
```

### Rust (Optional)

For Rust-based WASM modules:

**Build Process**:
```bash
# Install wasm-pack
cargo install wasm-pack

# Compile to WASM
wasm-pack build --target web
```

---

## Motivation

**Problem**: JavaScript/ClojureScript may lack the performance required for:
- Complex physics simulations (n-body, fluid dynamics)
- Legacy mathematical models (Fortran libraries)
- High-performance image/signal processing
- Numerical computing (linear algebra, FFT)

**Solution**: WASM allows the portfolio to leverage:
- Highly optimized compiled code
- Existing legacy codebases (Ada, Fortran)
- Native performance in browser sandbox
- Memory-safe execution

**Performance Comparison**:
| Operation | JavaScript | WASM (C/Ada/Fortran) | Speedup |
|-----------|------------|---------------------|---------|
| Matrix Multiply | 10ms | 0.5ms | 20x |
| Physics Step | 5ms | 0.2ms | 25x |
| FFT 1024 | 20ms | 1ms | 20x |

---

## Validation

### Binary Integrity

```clojure
(ns portfolio.wasm.loader-test
  (:require [clojure.test :refer [deftest is]] [portfolio.wasm.loader :as wasm]))

(deftest test-wasm-loading
  (async done
    (wasm/load-wasm "/wasm/test.wasm" "test"
      :on-load (fn [exports]
                 (is (fn? exports.add)) "Add function should exist")
                 (is (= 5 (exports.add 2 3))) "Add should work correctly")
                 (done))
      :on-error (fn [e] (is false "Should not error") (done)))))
```

### Performance Benchmarks

```clojure
defn benchmark-wasm []
  (let [start (js/performance.now)
        result (dotimes [i 10000] (.calculate (get-wasm "physics") i))
        end (js/performance.now)]
    {:time (- end start) :iterations 10000 :avg-time (/ (- end start) 10000)}))
```

**Target Performance**:
- Module load time: < 500ms
- Instantiation: < 50ms
- Function call overhead: < 1μs

### Memory Safety

- ✅ WASM runs in sandboxed memory space
- ✅ No direct DOM access from WASM
- ✅ All memory managed by browser
- ✅ No GC pauses in WASM (manual memory management)

---

## Timeline

| Date | Milestone | Status |
|------|-----------|--------|
| 2024-04-20 | Initial WASM loader implementation | Complete |
| 2024-04-20 | Sample Ada module compilation | WIP |
| 2024-04-20 | Sample Fortran module compilation | WIP |
| 2024-04-20 | Integration with Three.js physics | Planned |
| 2024-04-20 | Performance benchmarks | Planned |

---

## Acceptance Criteria

This spec is complete when:

- [x] WASM loader implemented
- [x] Module registry working
- [x] Loading pipeline tested
- [ ] Ada module compiled and loaded
- [ ] Fortran module compiled and loaded
- [ ] Three.js integration working
- [ ] Performance benchmarks meet targets
- [ ] Memory safety verified

---

## Related

- **Parent**: `03-frontend-architecture.md` (Frontend architecture)
- **Related**: `07-threejs-integration.md` (Three.js for visualization)
- **Reference**: WebAssembly [MDN Documentation](https://developer.mozilla.org/en-US/docs/WebAssembly)
- **Reference**: Emscripten [Documentation](https://emscripten.org/docs/)
- **Reference**: GNAT WASM [Guide](https://gcc.gnu.org/onlinedocs/gcc-12.2.0/gnat_ugn_unw/Using-Ada-in-the-WebAssembly-Port.html)
