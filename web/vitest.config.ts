import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { defineConfig } from "vitest/config";

/** Exclusões do módulo "web" em config/cobertura-exclusoes.txt (tipo "arquivo", padrão glob). */
function exclusoes(): string[] {
  return readFileSync(resolve(__dirname, "../config/cobertura-exclusoes.txt"), "utf-8")
    .split("\n")
    .map((linha) => linha.trim())
    .filter((linha) => linha && !linha.startsWith("#"))
    .map((linha) => linha.split("|").map((parte) => parte.trim()))
    .filter((partes) => {
      if (partes.length !== 4 || !partes[3]) throw new Error(`Exclusão sem justificativa: ${partes.join(" | ")}`);
      return partes[0] === "web" && partes[1] === "arquivo";
    })
    .map((partes) => partes[2]);
}

export default defineConfig({
  resolve: { alias: { "@": resolve(__dirname, "src") } },
  test: {
    include: ["src/**/*.test.ts"],
    coverage: {
      provider: "v8",
      include: ["src/**/*.{ts,tsx}"],
      exclude: ["src/**/*.test.ts", ...exclusoes()],
      reporter: ["text", "json-summary"],
      thresholds: { lines: 90 },
    },
  },
});
