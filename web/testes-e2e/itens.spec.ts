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
  await expect(page.getByText("Tentar novamente")).toBeVisible();
  await expect(page).toHaveScreenshot("itens-erro.png");
});

test("erro: botão com texto, rótulo, alvo de 48 px e foco visível pelo teclado", async ({ page }) => {
  await simularApi(page, "erro");
  await page.goto("/");

  const botao = page.getByRole("button", { name: "Tentar carregar os itens novamente", exact: true });
  await expect(botao).toHaveText("Tentar novamente");
  await expect(botao).toHaveAttribute("aria-label", "Tentar carregar os itens novamente");

  await expect(botao).toHaveCSS("min-width", "48px");
  await expect(botao).toHaveCSS("min-height", "48px");
  const caixa = await botao.boundingBox();
  expect(caixa?.width).toBeGreaterThanOrEqual(48);
  expect(caixa?.height).toBeGreaterThanOrEqual(48);

  await page.keyboard.press("Tab");
  await expect(botao).toBeFocused();
  await expect(botao).toHaveCSS("outline-style", "solid");
  await expect(botao).toHaveCSS("outline-width", "2px");
  await expect(botao).toHaveCSS("outline-color", "rgb(103, 80, 164)");
  await expect(botao).toHaveCSS("outline-offset", "2px");
});

test("principal: total entre o título e a lista, com as medidas e cores da especificação", async ({ page }) => {
  await simularApi(page, "itens");
  await page.goto("/");

  const titulo = page.getByRole("heading", { name: "Itens" });
  const total = page.locator("main > h1 + p");
  await expect(total).toHaveCSS("font-size", "14px");
  await expect(total).toHaveCSS("font-weight", "400");
  await expect(total).toHaveCSS("line-height", "20px");
  await expect(total).toHaveCSS("color", "rgb(97, 97, 97)");

  const caixaTitulo = (await titulo.boundingBox())!;
  const caixaTotal = (await total.boundingBox())!;
  const caixaLista = (await page.getByRole("list").boundingBox())!;
  expect(caixaTotal.x).toBeCloseTo(caixaTitulo.x, 0);
  expect(caixaTotal.height).toBeCloseTo(20, 0);
  expect(caixaTotal.y - (caixaTitulo.y + caixaTitulo.height)).toBeCloseTo(4, 0);
  expect(caixaLista.y - (caixaTotal.y + caixaTotal.height)).toBeCloseTo(16, 0);
});

test("principal: o leitor de tela recebe o rótulo do total, entre o título e a lista, sem foco", async ({ page }) => {
  await simularApi(page, "itens");
  await page.goto("/");

  const total = page.locator("main > h1 + p");
  await expect(total.locator("[aria-hidden='true']")).toHaveText("3 itens · 6 unidades");
  for (const atributo of ["aria-label", "aria-live", "role", "tabindex"]) {
    expect(await total.getAttribute(atributo)).toBeNull();
  }

  const rotulo = total.getByText("3 itens, 6 unidades", { exact: true });
  await expect(rotulo).not.toHaveAttribute("aria-hidden", "true");
  await expect(rotulo).not.toHaveCSS("display", "none");
  await expect(rotulo).toHaveCSS("visibility", "visible");
  await expect(rotulo).toHaveCSS("position", "absolute");
  await expect(rotulo).toHaveCSS("width", "1px");
  await expect(rotulo).toHaveCSS("height", "1px");

  // A árvore de acessibilidade deixa de fora o texto com aria-hidden.
  await expect(page.getByRole("main")).toMatchAriaSnapshot(`
    - heading "Itens" [level=1]
    - paragraph: 3 itens, 6 unidades
    - list
  `);

  await page.keyboard.press("Tab");
  expect(await page.evaluate(() => document.activeElement?.closest("main") ?? null)).toBeNull();
});

for (const [estado, resposta, sinal] of [
  ["vazio", "vazio", "Nenhum item."],
  ["carregando", "pendente", "Carregando itens"],
  ["erro", "erro", "Não foi possível carregar os itens."],
] as const) {
  test(`${estado}: sem total e sem espaço reservado para ele`, async ({ page }) => {
    await simularApi(page, resposta);
    await page.goto("/");
    await expect(estado === "carregando" ? page.getByLabel(sinal) : page.getByText(sinal)).toBeVisible();

    await expect(page.getByText(/unidades?/)).toHaveCount(0);
    await expect(page.getByRole("heading", { name: "Itens" })).toHaveCSS("margin-bottom", "16px");
  });
}

test("erro: tentar novamente carrega sem total e depois mostra o total dos dados novos", async ({ page }) => {
  let chamadas = 0;
  let falhar = true;
  let liberar = () => {};
  const liberada = new Promise<void>((resolver) => (liberar = resolver));
  await page.route("**/itens", async (rota) => {
    chamadas += 1;
    if (falhar) return rota.fulfill({ status: 500, body: "{}" });
    await liberada;
    return rota.fulfill({ json: [{ id: "1", nome: "Leite", quantidade: 1 }] });
  });
  await page.goto("/");
  const botao = page.getByRole("button", { name: "Tentar carregar os itens novamente" });
  await expect(botao).toBeVisible();
  const chamadasAntes = chamadas;

  falhar = false;
  await botao.click();
  await expect(page.getByLabel("Carregando itens")).toBeVisible();
  await expect(page.getByText(/unidades?/)).toHaveCount(0);

  liberar();
  await expect(page.getByText("1 item · 1 unidade", { exact: true })).toBeVisible();
  expect(chamadas).toBeGreaterThan(chamadasAntes);
});
