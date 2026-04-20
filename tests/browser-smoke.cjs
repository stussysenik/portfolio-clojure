const { spawn, spawnSync } = require("node:child_process");
const process = require("node:process");
const { setTimeout: delay } = require("node:timers/promises");
const { chromium } = require("playwright");

const PORT = 4180;
const BASE_URL = `http://127.0.0.1:${PORT}`;
const START_TIMEOUT_MS = 45000;

async function waitForServer(url, timeoutMs) {
  const startedAt = Date.now();

  while (Date.now() - startedAt < timeoutMs) {
    try {
      const response = await fetch(url);
      if (response.ok) return;
    } catch (_) {
      // Server is still starting.
    }

    await delay(500);
  }

  throw new Error(`Timed out waiting for ${url}`);
}

async function main() {
  const build = spawnSync("./bin/build", [], {
    cwd: process.cwd(),
    stdio: "inherit"
  });

  if (build.status !== 0) {
    process.exit(build.status ?? 1);
  }

  const server = spawn("./bin/prod", ["--port", String(PORT)], {
    cwd: process.cwd(),
    stdio: ["ignore", "pipe", "pipe"]
  });

  let logs = "";
  const appendLogs = chunk => {
    logs += chunk.toString();
  };

  server.stdout.on("data", appendLogs);
  server.stderr.on("data", appendLogs);

  let browser;

  try {
    await waitForServer(BASE_URL, START_TIMEOUT_MS);

    browser = await chromium.launch({ headless: true });
    const page = await browser.newPage();

    await page.goto(BASE_URL, { waitUntil: "domcontentloaded" });

    await page.getByRole("link", { name: "Stüssy Senik" }).waitFor({ timeout: 15000 });
    await page.getByText("Creative technologist. Design engineer. Interface systems, coded artifacts, and interactive tools.").waitFor({ timeout: 15000 });
    await page.getByRole("heading", { name: "Selected Works" }).waitFor({ timeout: 15000 });

    await page.goto(`${BASE_URL}#works`, { waitUntil: "domcontentloaded" });
    await page.getByRole("heading", { name: "Live surfaces, colored entries, and small internet objects." }).waitFor({ timeout: 15000 });
    await page.getByText("This page stays closer to the old site logic").waitFor({ timeout: 15000 });

    const title = await page.title();
    if (!title.includes("Stüssy Senik")) {
      throw new Error(`Unexpected page title: ${title}`);
    }

    console.log(`Browser smoke passed at ${BASE_URL}`);
  } catch (error) {
    const detail = logs.trim() ? `\n\nServer output:\n${logs}` : "";
    throw new Error(`${error.message}${detail}`);
  } finally {
    if (browser) {
      await browser.close();
    }

    server.kill("SIGTERM");
    await delay(500);

    if (!server.killed) {
      server.kill("SIGKILL");
    }
  }
}

main().catch(error => {
  console.error(error.stack || error.message);
  process.exit(1);
});
