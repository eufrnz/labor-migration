// Takes full-page screenshots of the given routes at mobile (390px) and desktop (1440px) widths.
// Usage: node scripts/screenshots.mjs <baseUrl> <outputDir> <route> [route...]
// Used to compare the legacy Laravel screens with the new Next.js ones (docs/screenshots/).
import { mkdirSync } from "node:fs";
import { chromium } from "@playwright/test";

const VIEWPORTS = [
  ["mobile", 390, 844],
  ["desktop", 1440, 900],
];

const [baseUrl, outputDir, ...routes] = process.argv.slice(2);
if (!baseUrl || !outputDir || routes.length === 0) {
  console.error("Usage: node scripts/screenshots.mjs <baseUrl> <outputDir> <route> [route...]");
  process.exit(1);
}
mkdirSync(outputDir, { recursive: true });

const browser = await chromium.launch();
for (const [label, width, height] of VIEWPORTS) {
  const page = await browser.newPage({ viewport: { width, height } });
  const errors = [];
  page.on("pageerror", (error) => errors.push(error.message));
  page.on("console", (message) => message.type() === "error" && errors.push(message.text()));
  for (const route of routes) {
    await page.goto(baseUrl + route, { waitUntil: "networkidle" });
    await page.waitForTimeout(1200);
    const name = route.replace(/^\//, "").replace(/\//g, "_") || "index";
    await page.screenshot({ path: `${outputDir}/${name}-${label}.png`, fullPage: true });
  }
  if (errors.length > 0) {
    console.log(`${label} console errors:`, errors);
  }
  await page.close();
}
await browser.close();
console.log(`Screenshots saved to ${outputDir}`);
