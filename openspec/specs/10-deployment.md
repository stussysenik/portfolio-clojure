# Specification: Deployment and Infrastructure

> **ID**: `10-deployment`
> **Type**: Infrastructure
> **Status**: Draft
> **Author**: @me
> **Parent Spec**: `00-projectile`
> **Related Files**: `Dockerfile`, `bin/build`

---

## 🎯 Summary

This specification defines the deployment pipeline and infrastructure for the Designer's OS Portfolio, ensuring reliable, scalable, and reproducible delivery.

---

## 🏗️ Architecture

The deployment strategy is based on **containerization** and **automated CI/CD**, targeting modern cloud platforms.

### 1. Containerization (Docker)

- **Multi-stage Builds**: Separates the build environment (Clojure CLI, dependencies) from the runtime environment (JRE) to minimize image size.
- **Base Image**: Uses a lightweight JRE image for production.
- **Port Mapping**: The application exposes port 3000 by default.

### 2. Deployment Targets

- **Railway.app**: Primary target for automated deployments from GitHub.
- **Fly.io**: Secondary target for edge deployment and global distribution.
- **GitHub Container Registry (GHCR)**: Used for storing versioned Docker images.

---

## 🔧 Technical Components

### Docker Configuration Pattern

```dockerfile
FROM clojure:openjdk-17-slim-buster AS builder
COPY . .
RUN clojure -M:build

FROM openjdk:17-slim-buster
COPY --from=builder /app/target/app.jar .
CMD ["java", "-jar", "app.jar"]
```

### Build Script (`bin/build`)

A dedicated build script handles dependency resolution, AOT compilation, and asset preparation.

---

## 📋 Integration Patterns

### 1. Continuous Deployment
Every push to the `main` branch triggers a GitHub Action that builds the Docker image and deploys it to the primary hosting provider.

### 2. Environment Variables
Sensitive data (API keys, database credentials) are never stored in the image and must be provided via the hosting provider's environment management system.

---

## ✅ Motivation

**Problem**: Manual deployments are error-prone and lead to "it works on my machine" issues.

**Solution**: By standardizing on Docker and automated CI/CD, we ensure that every deployment is identical and verifiable.

---

## 🧪 Validation

- **Build Success**: Verify Docker images build without errors.
- **Startup Integrity**: Verify the container starts and the Electric server is reachable.
- **Scaling**: Test application behavior under increased load or multiple instances.

---

## 📅 Timeline

- [x] Initial Dockerfile
- [x] Build script scaffold
- [ ] GitHub Actions for CI
- [ ] Production deployment to Railway
