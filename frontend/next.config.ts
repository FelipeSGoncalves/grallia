import type { NextConfig } from "next";

const apiUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8000/mooc";
const apiOrigin = new URL(apiUrl).origin;
const isDev = process.env.NODE_ENV === "development";

// De onde a página pode carregar cada coisa. Serviço externo novo precisa entrar aqui
const contentSecurityPolicy = [
  "default-src 'self'",
  // O Next e o script do tema ficam dentro do HTML; o player carrega a API do YouTube
  `script-src 'self' 'unsafe-inline' https://www.youtube.com${isDev ? " 'unsafe-eval'" : ""}`,
  "style-src 'self' 'unsafe-inline'",
  `img-src 'self' data: blob: ${apiOrigin} https://i.ytimg.com`,
  "font-src 'self' data:",
  `connect-src 'self' ${apiOrigin}${isDev ? " ws:" : ""}`,
  "frame-src https://www.youtube.com https://www.youtube-nocookie.com",
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'",
  "frame-ancestors 'none'",
].join("; ");

const securityHeaders = [
  { key: "Content-Security-Policy", value: contentSecurityPolicy },
  // O YouTube exige o cabeçalho Referer nos players incorporados (senão mostra o erro 153)
  { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
  { key: "X-Content-Type-Options", value: "nosniff" },
  { key: "X-Frame-Options", value: "DENY" },
  { key: "Permissions-Policy", value: "camera=(), microphone=(), geolocation=()" },
  // Só com HTTPS: o navegador passa a recusar o endereço sem ele
  ...(apiUrl.startsWith("https://")
    ? [{ key: "Strict-Transport-Security", value: "max-age=31536000" }]
    : []),
];

const nextConfig: NextConfig = {
  // Adicione esta configuração de imagens:
  images: {
    unoptimized: true,
    remotePatterns: [
      {
        protocol: "http",
        hostname: "localhost",
        port: "8080",
        pathname: "/mooc/courses/**", // Permite qualquer imagem dentro da rota de cursos
      },
    ],
  },
  
  poweredByHeader: false,

  async headers() {
    return [{ source: "/:path*", headers: securityHeaders }];
  },

  eslint: {
    ignoreDuringBuilds: true,
  },
};



export default nextConfig;