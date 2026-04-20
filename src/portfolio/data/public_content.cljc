(ns portfolio.data.public-content)

(def profile
  {:name "Stüssy Senik"
   :masthead-copy "Creative technologist. Design engineer. Interface systems, coded artifacts, and interactive tools."
   :short-bio "Building at the intersection of engineering, creative production, and design, from code to camera."
   :location "NYC / PRAGUE"
   :availability "Available for projects"
   :email "itsmxzou@gmail.com"
   :connections [{:label "GitHub" :href "https://github.com/stussysenik"}
                 {:label "LinkedIn" :href "https://www.linkedin.com/in/mxzou"}
                 {:label "Instagram" :href "https://instagram.com/mx.zou"}
                 {:label "IMDB" :href "https://www.imdb.com/name/nm14502866/"}
                 {:label "Email" :href "mailto:itsmxzou@gmail.com"}]})

(def hero
  {:eyebrow "~/portfolio available"
   :title (:name profile)
   :tagline (:short-bio profile)
   :status (:availability profile)
   :primary-cta {:href "#works" :label "Open works"}
   :secondary-cta {:href "#cv" :label "Open CV"}})

(def works
  [{:slug "curate-your-own-network"
    :year 2026
    :month 1
    :title "mymind.com clone"
    :featured "orange"
    :category "personal software"
    :description "A networked thinking surface for collecting and relating ideas."
    :tools ["ClojureScript" "UI Engineering" "Creative Coding"]
    :canonical-url "https://curate-your-own-network.stussysenik.com"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "Open in a dedicated tab for the cleanest experience."
    :links [{:label "visit site" :url "https://curate-your-own-network.stussysenik.com"}]}
   {:slug "ipod-emulator"
    :year 2026
   :month 1
   :title "iPod emulator"
   :featured "cloud"
    :category "interface study"
    :description "A tactile music player recreation with device-native interaction cues."
    :tools ["JavaScript" "WebGL" "Audio UI"]
    :canonical-url "https://ipod-music.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "Better launched externally because the interaction footprint is full-device."
    :links [{:label "visit site" :url "https://ipod-music.vercel.app"}]}
   {:slug "spinning-wheel-filter"
    :year 2026
    :month 1
    :title "spinning wheel AR face filter lottery"
    :featured "ocean"
    :category "AR/XR"
    :description "An AR face filter that turns chance into a live performance mechanic."
    :tools ["JavaScript" "WebGL" "ARKit"]
    :canonical-url "https://spinning-wheel-filter.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "Camera-driven work stays external-first."
    :links [{:label "visit site" :url "https://spinning-wheel-filter.vercel.app"}]}
   {:slug "uyr-problem"
    :year 2025
    :month 12
    :title "uyr-problem"
    :featured "cloud"
    :category "tool"
    :description "A playful recipe and food interaction experiment."
    :tools ["JavaScript" "Interaction Design"]
    :canonical-url "https://uyr-problem.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "Linked as a standalone experiment."
    :links [{:label "visit site" :url "https://uyr-problem.vercel.app"}]}
   {:slug "infinite-checklist"
    :year 2025
    :month 12
    :title "infinite checklist"
    :category "tool"
    :description "A constraint-driven productivity experiment with endless nested tasks."
    :tools ["Web App" "Product Design"]
    :canonical-url "https://infinite-checklist.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "External launch only in the first pass."
    :links [{:label "visit site" :url "https://infinite-checklist.vercel.app"}]}
   {:slug "clean-writer"
    :year 2025
   :month 12
    :title "typewriter that doesn't delete, or can't go back"
    :featured "gold"
    :category "tool"
    :description "A writing tool that removes deletion as an option to force momentum."
    :tools ["JavaScript" "Creative Tools"]
    :canonical-url "https://clean-writer.mxzou.com"
    :canonical-label "Visit site"
    :preview-url "https://clean-writer.vercel.app"
    :preview-label "Preview deploy"
    :embed-url "https://clean-writer.mxzou.com"
    :embed-label "Open live demo"
    :embed-mode :inline
    :notes "Primary inline demo target for the live-demo backbone."
    :links [{:label "visit site" :url "https://clean-writer.mxzou.com"}]}
   {:slug "creative-block"
    :year 2025
    :month 12
    :title "ARE YOU HAVING A CREATIVE BLOCK?"
    :featured "ocean"
    :category "art"
    :description "An interventionist prompt machine for unsticking creative energy."
    :tools ["Experience Design" "Art Direction"]
    :canonical-url "https://creative-block.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "Presented as an external artifact in this pass."
    :links [{:label "visit site" :url "https://creative-block.vercel.app"}]}
   {:slug "bboy-filter"
    :year 2025
    :month 12
    :title "AR b-boy filter"
    :featured "pink"
    :category "AR/XR"
    :description "A motion-first AR filter tuned for rhythm and dance."
    :tools ["AR" "Interaction Design"]
    :canonical-url "https://bboy-filter.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "AR runtime remains external to avoid broken framing."
    :links [{:label "visit site" :url "https://bboy-filter.vercel.app"}]}
   {:slug "ph213-electricity-concepts"
    :year 2024
    :month 11
    :title "PH-213 electricity concepts viz"
    :featured "electric-green"
    :category "science"
    :description "An educational visualization system for abstract physics concepts."
    :tools ["Visualization" "Education" "Web"]
    :canonical-url "https://ph213.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "Linked outward while the portfolio backbone matures."
    :links [{:label "visit site" :url "https://ph213.vercel.app"}]}
   {:slug "dvd-corner-video-animation"
    :year 2025
    :month 2
    :title "DVD corner video animation"
    :category "art"
    :description "A screen-saver form stretched into a playful motion artifact."
    :tools ["Three.js" "Motion"]
    :canonical-url "https://dvd-video-animation.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "External launch keeps the motion artifact full-bleed."
    :links [{:label "visit site" :url "https://dvd-video-animation.vercel.app"}]}
   {:slug "wavelength-radio"
    :year 2024
    :month 10
    :title "@WAVELENGTH RADIO"
    :featured "cloud"
    :category "music DJ"
    :description "An internet radio concept with identity, visuals, and sonic texture."
    :tools ["Web Audio" "Brand Systems"]
    :canonical-url "https://wavelength-radio.vercel.app"
    :canonical-label "Visit site"
    :embed-mode :external
    :notes "Standalone listening experience for now."
    :links [{:label "visit site" :url "https://wavelength-radio.vercel.app"}]}])

(def blog-posts
  [{:slug "webgpu-compute" :title "WebGPU Compute Shaders for Generative Art" :publishedAt "2026-04-10" :excerpt "A deep dive into using WebGPU compute shaders for real-time generative art." :tags ["webgpu" "graphics" "rust"]}
   {:slug "clojure-svelte" :title "Expressiveness in UI: Clojure and Svelte" :publishedAt "2026-03-25" :excerpt "How we ported portfolio logic to Clojure while keeping a fast frontend iteration loop." :tags ["clojure" "svelte" "architecture"]}
   {:slug "minimalism" :title "Digital Minimalism in 2026" :publishedAt "2026-02-15" :excerpt "Why websites should be fast, legible, and respectful of attention." :tags ["design" "minimalism" "ux"]}])

(def talks
  [{:title "Electric Clojure: Differential Dataflow for UI"
    :event "reClojure 2025"
    :date "2025-12"
    :type "Conference"
    :url "#"}
   {:title "Spatial Programming Environments"
    :event "Design Systems Conf"
    :date "2025-09"
    :type "Workshop"
    :url "#"}
   {:title "The Malleable Web"
    :event "Berlin JS Meetup"
    :date "2025-06"
    :type "Meetup"
    :url "#"}])

(def cv
  {:name (:name profile)
   :title "Design Engineer"
   :location (:location profile)
   :bio "Building tools for thought and spatial interfaces across code, motion, visual systems, and creative production."
   :experience
   [{:role "Senior Design Engineer"
     :company "Independent practice"
     :period "2023 — Present"
     :description "Independent practice spanning software, spatial experiences, and creative tools."}
    {:role "Design Engineer"
     :company "Studio and client work"
     :period "2020 — 2023"
     :description "Interactive work for cultural institutions and technology clients."}]
   :education
   [{:degree "MFA, Interaction Design"
     :school "University of Arts"
     :year "2018"}
    {:degree "BA, Computer Science"
     :school "Technical University"
     :year "2016"}]
   :skills
   [["Languages" "Clojure, ClojureScript, JavaScript, TypeScript, Rust, Ada"]
    ["Frameworks" "Electric, SvelteKit, React, Next.js, Three.js"]
    ["Tools" "XTDB, Convex, Figma, Blender, After Effects"]
    ["Platforms" "Web, iOS, macOS, WebGL, WASM"]]})

(def likes
  [{:title "Typography"
    :items ["Klim" "Lineto" "Optimo" "Grilli Type" "Dinamo"]}
   {:title "Engineering"
    :items ["Clojure" "Svelte" "Rust" "Vercel" "Convex" "Zig"]}])

(def gifts
  {:body "Books, postcards, art supplies, and strange physical artifacts are always welcome. The point is exchange, not merch."
   :manifesto ["Give without expectation of return"
               "Share knowledge freely"
               "Credit your sources and inspirations"
               "Build in public"]
   :contact (:email profile)})

(def process-steps
  [{:title "01 Research & Discovery"
    :description "Map constraints, observe edge cases, and find the latent shape of the problem."}
   {:title "02 Prototype & Explore"
    :description "Build, break, rebuild. Prefer artifacts over opinions."}
   {:title "03 Refine"
    :description "Push typography, interaction rhythm, and implementation quality until they feel inevitable."}
   {:title "04 Ship & Document"
    :description "Release, write, and preserve the decision trail."}])

(def labs
  [{:title "WebGPU Renderer"
    :status :active
    :description "Real-time path tracing experiments with compute shaders."
    :tech ["WebGPU" "WGSL"]}
   {:title "UIx Sidecar"
    :status :active
    :description "A React-powered UIx surface mounted alongside Electric for sidecar tooling."
    :tech ["UIx" "React" "shadow-cljs"]}
   {:title "WASM Compute"
    :status :planned
    :description "Ada and Fortran compiled for in-browser compute."
    :tech ["Ada" "Fortran" "Emscripten"]}])

(def academia
  [{:title "A Novel Approach to Real-Time Fluid Simulation in WebAssembly"
    :venue "SIGGRAPH 2025"
    :authors "Mengxuan Zou"
    :year "2025"}
   {:title "Evaluating OKLCH Color Space for Accessible UI Design"
    :venue "HCI International 2024"
    :authors "Mengxuan Zou"
    :year "2024"}])

(def os-facts
  [["Runtime" "Electric Clojure v3"]
   ["Public Shell" "Electric client + hash routes + UIx sidecar"]
   ["Data Source" "XTDB seeded from Clojure data namespaces"]
   ["Database" "XTDB 1.x on RocksDB"]
   ["Transport" "WebSocket when Electric is mounted"]
   ["Rendering" "Electric DOM3"]
   ["CSS" "Tailwind utilities + Garden tokens"]
   ["Bitemporal" "XTDB valid-time ready"]
   ["Research Features" "Tracked separately from hiring shell"]])

(def topology-art
  "CLIENT
  ├─ Electric UI shell
  ├─ Hero
  ├─ Colorful Works Table
  ├─ Works Archive
  └─ Blog / CV / Talks

SERVER
  ├─ Ring + Electric websocket adapter
  ├─ Compiled Electric entrypoint
  └─ XTDB boot and public-content seed")

(defn sort-entries [entries]
  (sort-by (fn [entry]
             [(- (:year entry)) (-(or (:month entry) 0))])
           entries))

(def sorted-works
  (vec (sort-entries works)))
