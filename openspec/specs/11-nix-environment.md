# Specification: Nix Development Environment

> **ID**: `11-nix-environment`
> **Type**: Infrastructure
> **Status**: Complete
> **Author**: @me
> **Parent Spec**: `10-deployment`
> **Related Files**: `flake.nix`, `.envrc`

---

## 🎯 Summary

This specification defines the **Nix-based development environment**, ensuring that all contributors have an identical, reproducible toolchain.

---

## 🏗️ Architecture

The environment is managed using **Nix Flakes**, providing a declarative way to specify all system-level dependencies.

### 1. Dependency Management

The following tools are provided by the Nix shell:
- **Clojure CLI**: Dependency management and build tool.
- **Java (JDK 17+)**: The JVM runtime for Clojure.
- **Node.js (18+)**: Required for Three.js and asset processing.
- **WASM Toolchain**: GNAT (for Ada) and Emscripten (for Fortran/C++) compilers.
- **Deployment**: Railway and Fly.io CLIs.

### 2. Dev Shell (`nix develop`)

By running `nix develop`, the user's shell is instantly populated with all required binaries and environment variables, without polluting the global system state.

### 3. Automatic Environment Loading

With `direnv` integration, the Nix shell is loaded automatically upon entering the project directory.

---

## 🔧 Technical Components

### Flake Structure (Implemented)

```nix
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
            clojure
            openjdk17
            nodejs_18
            nodePackages.postcss-cli
            emscripten
            gnat
            railway
            flyctl
          ];
        };
      }
    );
}
```

### Direnv Configuration

A `.envrc` file at the project root contains `use flake` to enable automatic Nix shell activation.

---

## 📋 Integration Patterns

### 1. Unified Toolchain
All development tasks (running the server, compiling WASM, building for production) are performed using the tools provided by Nix, ensuring consistency across different operating systems (Linux, macOS).

### 2. Deterministic Builds
Nix ensures that the exact same versions of all dependencies are used in every environment, eliminating the "dependency hell" common in multi-language projects.

---

## ✅ Motivation

**Problem**: Managing multiple language runtimes (Java, Node, Ada, Fortran) and their specific compiler versions is difficult and prone to conflict.

**Solution**: Nix provides an isolated, reproducible environment that manages these complexities automatically.

---

## 🧪 Validation

- **Environment Isolation**: Verify that dependencies are available only within the Nix shell.
- **Tool Versioning**: Verify that `clojure --version`, `java -version`, etc., match the specified versions.
- **Cross-Platform Compatibility**: Test on both Linux and macOS.
- **Direnv Activation**: `direnv allow` and confirm the shell loads.

---

## 📅 Timeline

- [x] Create `flake.nix`
- [x] Configure `devShell` with all required compilers
- [x] Add `direnv` support for automatic shell loading
- [x] **(Final)** Mark spec as `Complete`
