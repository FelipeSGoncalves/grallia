"use client";

import AntdRegistry from "@/lib/antd-registry";
import { ThemeProvider, themeScript } from "@/lib/theme";
import { brand } from "@/lib/brand";
import { AuthProvider } from "@/hooks/useAuth";
import "./global.css";

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    // O script abaixo muda o tema do <html> antes de o React assumir a página
    <html lang="pt-BR" data-tema="claro" suppressHydrationWarning>
      <head>
        <title>{brand.name}</title>
        <meta name="description" content={brand.description} />
        <link rel="icon" type="image/png" href={brand.symbol} />
        <script dangerouslySetInnerHTML={{ __html: themeScript }} />
      </head>
      <body>
        <AntdRegistry>
          <ThemeProvider>
            <AuthProvider>
              {children}
            </AuthProvider>
          </ThemeProvider>
        </AntdRegistry>
      </body>
    </html>
  );
}
