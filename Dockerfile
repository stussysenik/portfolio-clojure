# Dockerfile for portfolio-clojure (Electric + XTDB)
# Multi-stage build for optimal image size

# Stage 1: Build with all dependencies
FROM ghcr.io/hyperfiddle/electric:latest AS builder

WORKDIR /app

# Copy all source files
COPY . .

# Compile with Electric
RUN clojure -Spom -M -m electric.compiler

# Stage 2: Runtime image
FROM ghcr.io/hyperfiddle/electric:latest

WORKDIR /app

# Copy compiled artifacts from builder
COPY --from=builder /app/target /target
COPY --from=builder /app/resources /resources

# Copy source (for runtime compilation if needed)
COPY src/ src/
COPY deps.edn electric.edn xtdb.edn .

# Install Node.js for npm dependencies (Three.js)
RUN apt-get update && apt-get install -y curl && \
    curl -fsSL https://deb.nodesource.com/setup_18.x | bash - && \
    apt-get install -y nodejs && \
    rm -rf /var/lib/apt/lists/*

# Install Three.js
RUN npm install three @types/three

# Expose port
EXPOSE 3000

# Run the application
CMD ["clojure", "-M", "-m", "portfolio.system"]
