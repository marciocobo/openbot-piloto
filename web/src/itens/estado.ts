/** Estados da tela Itens: principal (conteudo), vazio, carregando e erro. */
export type Item = { id: string; nome: string; quantidade: number };

export type ItensEstado =
  | { tipo: "carregando" }
  | { tipo: "vazio" }
  | { tipo: "erro" }
  | { tipo: "conteudo"; itens: Item[] };

export type Buscar = (url: string) => Promise<Response>;

/** Lê GET {baseUrl}/itens (contrato em openapi/openapi.yaml) e devolve o estado da tela. */
export async function carregarItens(baseUrl: string, buscar: Buscar): Promise<ItensEstado> {
  let resposta: Response;
  try {
    resposta = await buscar(`${baseUrl}/itens`);
  } catch {
    return { tipo: "erro" };
  }
  if (!resposta.ok) return { tipo: "erro" };
  const itens = (await resposta.json()) as Item[];
  if (itens.length === 0) return { tipo: "vazio" };
  return {
    tipo: "conteudo",
    itens: [...itens].sort((a, b) => a.nome.toLowerCase().localeCompare(b.nome.toLowerCase(), "pt-BR")),
  };
}

export function textoQuantidade(quantidade: number): string {
  return `${quantidade} un.`;
}
