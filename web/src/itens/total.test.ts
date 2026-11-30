import { describe, expect, it } from "vitest";
import { totalDosItens } from "./total";

/** Itens fictícios com as quantidades pedidas. */
const lista = (...quantidades: number[]) =>
  quantidades.map((quantidade, i) => ({ id: String(i + 1), nome: `Item ${i + 1}`, quantidade }));

describe("totalDosItens", () => {
  it.each([
    ["exemplo da issue", [2, 1, 3], "3 itens · 6 unidades", "3 itens, 6 unidades"],
    ["um item", [2], "1 item · 2 unidades", "1 item, 2 unidades"],
    ["uma unidade", [1, 0], "2 itens · 1 unidade", "2 itens, 1 unidade"],
    ["zero unidades", [0], "1 item · 0 unidades", "1 item, 0 unidades"],
    ["sem separador de milhar", [1000, 200], "2 itens · 1200 unidades", "2 itens, 1200 unidades"],
    ["um item com uma unidade", [1], "1 item · 1 unidade", "1 item, 1 unidade"],
    ["lista sem itens usa o plural", [], "0 itens · 0 unidades", "0 itens, 0 unidades"],
  ])("%s", (_caso, quantidades, texto, rotulo) => {
    expect(totalDosItens(lista(...quantidades))).toEqual({ texto, rotulo });
  });

  it("separa as partes com o ponto médio U+00B7 e um espaço comum de cada lado", () => {
    expect(totalDosItens(lista(2, 1, 3)).texto.split(" · ")).toEqual(["3 itens", "6 unidades"]);
  });
});

// Teste da tarefa 6.9.2: falha de propósito para conferir que o merge com CI vermelho é recusado.
// Este PR é fechado sem merge.
import { test as testeQuebrado, expect as esperar } from "vitest";
testeQuebrado("falha de propósito (6.9.2)", () => {
  esperar(1).toBe(2);
});
