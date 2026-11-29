/** Linha do total da tela Itens (docs/telas/itens.md, "Texto do total"). */
import type { Item } from "./estado";

export type Total = {
  /** Texto visível, com o ponto médio (U+00B7) entre as partes. */
  texto: string;
  /** Rótulo de leitura de tela: o mesmo conteúdo, com vírgula no lugar do ponto médio. */
  rotulo: string;
};

/** Só o número 1 usa o singular. Sem separador de milhar. */
const contar = (numero: number, singular: string, plural: string) => `${numero} ${numero === 1 ? singular : plural}`;

/** Conta os itens e soma as quantidades da lista já carregada. */
export function totalDosItens(itens: Item[]): Total {
  const soma = itens.reduce((parcial, item) => parcial + item.quantidade, 0);
  const quantos = contar(itens.length, "item", "itens");
  const unidades = contar(soma, "unidade", "unidades");
  return { texto: `${quantos} · ${unidades}`, rotulo: `${quantos}, ${unidades}` };
}
