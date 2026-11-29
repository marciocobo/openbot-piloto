import type { ReactNode } from "react";
import "./globals.css";

export const metadata = { title: "Piloto" };

export default function Layout({ children }: { children: ReactNode }) {
  return (
    <html lang="pt-BR">
      <body style={{ margin: 0, fontFamily: "system-ui, sans-serif", background: "#fff", color: "#1c1b1f" }}>
        {children}
      </body>
    </html>
  );
}
