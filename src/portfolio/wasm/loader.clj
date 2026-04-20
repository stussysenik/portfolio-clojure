(ns portfolio.wasm.loader
  "Load and manage WASM modules (Ada, Fortran)")

(def wasm-modules (atom {}))

(defn load-wasm [url module-name & {:keys [on-load on-error]}]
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

(defn get-wasm [module-name]
  "Get loaded WASM module by name"
  (@wasm-modules module-name))

(defn initialize-wasm []
  "Initialize all WASM modules"
  (load-wasm "/wasm/physics.wasm" "physics" :on-load #(println "Physics WASM loaded"))
  (load-wasm "/wasm/ada-Compute.wasm" "ada" :on-load #(println "Ada WASM loaded"))
  (load-wasm "/wasm/fortran-math.wasm" "fortran" :on-load #(println "Fortran WASM loaded")))
