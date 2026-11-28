import { expect, test, type Page } from "@playwright/test";

// A API é simulada: as capturas não dependem de backend nem de dados reais.
const itens = [
  { id: "1", nome: "Arroz", quantidade: 2 },
  { id: "2", nome: "Café", quantidade: 1 },
  { id: "3", nome: "Feijão", quantidade: 3 },
];

async function simularApi(page: Page, resposta: "itens" | "vazio" | "erro" | "pendente") {
  await page.route("**/itens", async (rota) => {
    if (resposta === "pendente") return; // nunca responde: a tela fica carregando
    if (resposta === "erro") return rota.fulfill({ status: 500, body: "{}" });
    return rota.fulfill({ json: resposta === "vazio" ? [] : itens });
  });
}

test("principal", async ({ page }) => {
  await simularApi(page, "itens");
  await page.goto("/");
  await expect(page.getByText("Feijão")).toBeVisible();
  await expect(page).toHaveScreenshot("itens-principal.png");
});

test("vazio", async ({ page }) => {
  await simularApi(page, "vazio");
  await page.goto("/");
  await expect(page.getByText("Nenhum item.")).toBeVisible();
  await expect(page).toHaveScreenshot("itens-vazio.png");
});

test("carregando", async ({ page }) => {
  await simularApi(page, "pendente");
  await page.goto("/");
  await expect(page.getByLabel("Carregando itens")).toBeVisible();
  await expect(page).toHaveScreenshot("itens-carregando.png");
});

test("erro", async ({ page }) => {
  await simularApi(page, "erro");
  await page.goto("/");
  await expect(page.getByText("Tentar de novo")).toBeVisible();
  await expect(page).toHaveScreenshot("itens-erro.png");
});
