import { describe, expect, it } from "vitest";
import { carregarItens, textoQuantidade } from "./estado";

const resposta = (corpo: unknown, status = 200) =>
  new Response(JSON.stringify(corpo), { status, headers: { "Content-Type": "application/json" } });

describe("carregarItens", () => {
  it("busca em /itens e ordena por nome sem diferenciar maiúsculas", async () => {
    let url = "";
    const estado = await carregarItens("http://api.exemplo", async (u) => {
      url = u;
      return resposta([
        { id: "2", nome: "feijão", quantidade: 3 },
        { id: "1", nome: "Arroz", quantidade: 2 },
        { id: "3", nome: "café", quantidade: 1 },
      ]);
    });
    expect(url).toBe("http://api.exemplo/itens");
    expect(estado).toEqual({
      tipo: "conteudo",
      itens: [
        { id: "1", nome: "Arroz", quantidade: 2 },
        { id: "3", nome: "café", quantidade: 1 },
        { id: "2", nome: "feijão", quantidade: 3 },
      ],
    });
  });

  it("lista vazia vira estado vazio", async () => {
    expect(await carregarItens("x", async () => resposta([]))).toEqual({ tipo: "vazio" });
  });

  it("erro da API vira estado de erro", async () => {
    expect(await carregarItens("x", async () => resposta({}, 500))).toEqual({ tipo: "erro" });
  });

  it("sem conexão vira estado de erro", async () => {
    expect(await carregarItens("x", async () => { throw new TypeError("sem rede"); })).toEqual({ tipo: "erro" });
  });
});

describe("textoQuantidade", () => {
  it("mostra a unidade", () => {
    expect(textoQuantidade(2)).toBe("2 un.");
  });
});
