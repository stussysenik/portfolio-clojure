{
  description: "Designer's OS Portfolio - Electric Clojure + XTDB Environment";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = { self, nixpkgs, flake-utils }:
    flake-utils.lib.eachDefaultSystem (system:
      let
        pkgs = nixpkgs.legacyPackages.${system};
      in {
        devShells.default = pkgs.mkShell {
          buildInputs = with pkgs; [
            # JVM / Clojure
            clojure
            openjdk17
            
            # Frontend / Node
            nodejs_18
            nodePackages.postcss-cli
            
            # WASM / Native Compilers
            emscripten
            gnat
            
            # Database CLI
            # xtdb-cli (if available as a package)
            
            # Deployment
            railway
            flyctl
          ];

          shellHook = ''
            echo "✦ Welcome to the Designer's OS Portfolio Environment ✦"
            echo "Clojure $(clojure --version)"
            echo "Node $(node --version)"
            echo "PostCSS $(postcss --version)"
            echo "----------------------------------------------------"
            echo "Quick Start:"
            echo "  npm install        - Install frontend deps"
            echo "  npm run build:css  - Compile Tailwind"
            echo "  clojure -M -m portfolio.system - Start Electric Server"
          '';
        };
      }
    );
}
