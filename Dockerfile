FROM ghcr.io/hyperfiddle/electric:latest

WORKDIR /app

RUN apt-get update \
 && apt-get install -y curl ca-certificates gnupg \
 && curl -fsSL https://deb.nodesource.com/setup_20.x | bash - \
 && apt-get install -y nodejs \
 && rm -rf /var/lib/apt/lists/*

COPY package.json package-lock.json deps.edn shadow-cljs.edn xtdb.edn ./

RUN npm ci
RUN clojure -P

COPY . .

RUN ./bin/build

ENV PORT=8080

EXPOSE 8080

CMD ["./bin/prod"]
