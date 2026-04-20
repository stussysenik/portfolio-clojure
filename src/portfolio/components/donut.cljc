(ns portfolio.components.donut
  "ASCII donut torus renderer — pure function, works on JVM and CLJS.")

(def ^:const width 80)
(def ^:const height 24)
(def ^:const brightness-chars ".,-~:;=!*#$@")

(defn compute-frame
  "Pure function: rotation angles -> ASCII torus string."
  [a b]
  (let [sin-a #?(:clj (Math/sin a) :cljs (js/Math.sin a))
        cos-a #?(:clj (Math/cos a) :cljs (js/Math.cos a))
        sin-b #?(:clj (Math/sin b) :cljs (js/Math.sin b))
        cos-b #?(:clj (Math/cos b) :cljs (js/Math.cos b))
        tau #?(:clj (* 2.0 Math/PI) :cljs (* 2.0 js/Math.PI))
        bbuf #?(:clj (int-array (* width height) (int 32))
                :cljs (into-array (repeat (* width height) 32)))
        zbuf #?(:clj (double-array (* width height) 0.0)
                :cljs (into-array (repeat (* width height) 0.0)))]
    (loop [j (double 0.0)]
      (when (< j tau)
        (let [sin-j #?(:clj (Math/sin j) :cljs (js/Math.sin j))
              cos-j #?(:clj (Math/cos j) :cljs (js/Math.cos j))]
          (loop [i (double 0.0)]
            (when (< i tau)
              (let [sin-i #?(:clj (Math/sin i) :cljs (js/Math.sin i))
                    cos-i #?(:clj (Math/cos i) :cljs (js/Math.cos i))
                    h (+ cos-j 2.0)
                    d (/ 1.0 (+ (* sin-i h sin-a) (* sin-j cos-a) 5.0))
                    tv (- (* sin-i h cos-a) (* sin-j sin-a))
                    x (int (+ 40.0 (* 30.0 d (- (* cos-i h cos-b) (* tv sin-b)))))
                    y (int (+ 12.0 (* 15.0 d (+ (* cos-i h sin-b) (* tv cos-b)))))
                    o (+ x (* width y))
                    L (- (* (- (* sin-j sin-a) (* sin-i cos-j cos-a)) cos-b)
                         (* sin-i cos-j sin-a)
                         (* sin-j cos-a)
                         (* cos-i cos-j sin-b))
                    n (int (* 8 L))]
                (when (and (>= y 0) (< y height) (>= x 0) (< x width)
                           (> d (aget zbuf o)))
                  (aset zbuf o d)
                  (aset bbuf o (int (.charAt brightness-chars (min (dec (count brightness-chars)) (max 0 n))))))
                (recur (+ i 0.02)))))
          (recur (+ j 0.07)))))
    #?(:clj
       (let [sb (StringBuilder.)]
         (dotimes [idx (* width height)]
           (.append sb (char (aget bbuf idx)))
           (when (zero? (mod (inc idx) width))
             (.append sb "\n")))
         (str sb))
       :cljs
       (let [parts (array)]
         (dotimes [idx (* width height)]
           (.push parts (.fromCharCode js/String (aget bbuf idx)))
           (when (zero? (mod (inc idx) width))
             (.push parts "\n")))
         (.join parts "")))))
