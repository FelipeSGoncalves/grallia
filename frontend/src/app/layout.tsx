"use client";

import AntdRegistry from "@/lib/antd-registry";
import { VisualProvider, visualScript } from "@/lib/visual";
import { brand } from "@/lib/brand";
import { AuthProvider } from "@/hooks/useAuth";
import VisualSwitcher from "@/components/visual/VisualSwitcher";
import "./global.css";

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    // O script abaixo muda os atributos do <html> antes de o React assumir a página
    <html lang="pt-BR" data-visual="sobria" data-tema="claro" suppressHydrationWarning>
      <head>
        <title>{brand.name}</title>
        <meta name="description" content={brand.description} />
        <link rel="icon" type="image/png" href={brand.symbol} />
        <script dangerouslySetInnerHTML={{ __html: visualScript }} />
      </head>
      <body>
        <AntdRegistry>
          <VisualProvider>
            <AuthProvider>
              {children}
            </AuthProvider>
            <VisualSwitcher />
          </VisualProvider>
        </AntdRegistry>
      </body>
    </html>
  );
}
