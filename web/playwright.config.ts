import { defineConfig, devices } from "@playwright/test";

/** Capturas da tela Itens (design D12). Referências em testes-e2e/*-snapshots. Gravar: --update-snapshots. */
export default defineConfig({
  testDir: "testes-e2e",
  fullyParallel: true,
  reporter: [["list"], ["html", { open: "never" }]],
  use: { baseURL: "http://localhost:3000", locale: "pt-BR", timezoneId: "America/Sao_Paulo" },
  expect: { toHaveScreenshot: { animations: "disabled", maxDiffPixelRatio: 0.001 } },
  projects: [{ name: "chromium", use: { ...devices["iPhone 13"], defaultBrowserType: "chromium" } }],
  webServer: { command: "npm run start", url: "http://localhost:3000", reuseExistingServer: !process.env.CI },
});
