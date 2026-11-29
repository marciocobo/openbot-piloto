"use client";

import { useCallback, useEffect, useState } from "react";
import { carregarItens, textoQuantidade, type ItensEstado } from "@/itens/estado";
import { totalDosItens } from "@/itens/total";

const API = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/** Tela Itens nos quatro estados. Sem lógica: o estado vem de carregarItens. */
export default function Pagina() {
  const [estado, setEstado] = useState<ItensEstado>({ tipo: "carregando" });
  const carregar = useCallback(() => {
    setEstado({ tipo: "carregando" });
    carregarItens(API, fetch).then(setEstado);
  }, []);
  useEffect(carregar, [carregar]);
  const total = estado.tipo === "conteudo" ? totalDosItens(estado.itens) : null;

  return (
    <main style={{ padding: 16, maxWidth: 480, margin: "0 auto" }}>
      <h1 style={{ fontSize: 28, fontWeight: 400, margin: total ? "0 0 4px" : "0 0 16px" }}>Itens</h1>
      {total && (
        <p style={{ fontSize: 14, fontWeight: 400, lineHeight: "20px", color: "#616161", margin: "0 0 16px" }}>
          <span aria-hidden="true">{total.texto}</span>
          <span className="so-leitor-de-tela">{total.rotulo}</span>
        </p>
      )}
      {estado.tipo === "carregando" && (
        <div aria-label="Carregando itens" style={{ display: "grid", gap: 8 }}>
          {[0, 1, 2].map((i) => (
            <div key={i} style={{ height: 56, borderRadius: 8, background: "#e0e0e0" }} />
          ))}
        </div>
      )}
      {estado.tipo === "vazio" && <p style={{ color: "#616161", textAlign: "center", marginTop: 160 }}>Nenhum item.</p>}
      {estado.tipo === "erro" && (
        <div style={{ textAlign: "center", marginTop: 160 }}>
          <p>Não foi possível carregar os itens.</p>
          <button
            onClick={carregar}
            aria-label="Tentar carregar os itens novamente"
            className="botao-tentar-novamente"
          >
            Tentar novamente
          </button>
        </div>
      )}
      {estado.tipo === "conteudo" && (
        <ul style={{ listStyle: "none", padding: 0, margin: 0, display: "grid", gap: 8 }}>
          {estado.itens.map((item) => (
            <li key={item.id} style={{ height: 56, display: "flex", alignItems: "center", justifyContent: "space-between" }}>
              <span>{item.nome}</span>
              <span style={{ color: "#616161" }}>{textoQuantidade(item.quantidade)}</span>
            </li>
          ))}
        </ul>
      )}
    </main>
  );
}
