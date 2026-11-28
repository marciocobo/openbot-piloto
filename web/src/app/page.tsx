"use client";

import { useCallback, useEffect, useState } from "react";
import { carregarItens, textoQuantidade, type ItensEstado } from "@/itens/estado";

const API = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/** Tela Itens nos quatro estados. Sem lógica: o estado vem de carregarItens. */
export default function Pagina() {
  const [estado, setEstado] = useState<ItensEstado>({ tipo: "carregando" });
  const carregar = useCallback(() => {
    setEstado({ tipo: "carregando" });
    carregarItens(API, fetch).then(setEstado);
  }, []);
  useEffect(carregar, [carregar]);

  return (
    <main style={{ padding: 16, maxWidth: 480, margin: "0 auto" }}>
      <h1 style={{ fontSize: 28, fontWeight: 400, margin: "0 0 16px" }}>Itens</h1>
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
            aria-label="Tentar carregar os itens de novo"
            style={{ height: 48, padding: "0 24px", borderRadius: 24, border: 0, background: "#6750a4", color: "#fff", fontSize: 16 }}
          >
            Tentar de novo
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
