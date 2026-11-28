import type { NextConfig } from "next";

const config: NextConfig = {
  // Sem telemetria nem imagens remotas; o app só fala com a API do piloto.
  poweredByHeader: false,
};

export default config;
