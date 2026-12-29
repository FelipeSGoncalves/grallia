import { theme as antdTheme, type ThemeConfig } from "antd";

import type { Tema, Visual } from "./visual";

// O Ant Design calcula tons a partir destas cores, então elas precisam ser hexadecimais.
// Iguais a --cor-botao, --cor-destaque, --cor-fundo-card e --cor-texto-principal (src/app/variaveis.css)
const cores = {
  claro: { botao: "#1f5fc4", destaque: "#1f5fc4", fundo: "#ffffff", texto: "#14233f" },
  escuro: { botao: "#3570d4", destaque: "#7db6ff", fundo: "#131e32", texto: "#e6ecf7" },
};

export function getTheme(visual: Visual, tema: Tema): ThemeConfig {
  const { botao, destaque, fundo, texto } = cores[tema];

  return {
    algorithm: tema === "escuro" ? antdTheme.darkAlgorithm : antdTheme.defaultAlgorithm,
    token: {
      colorPrimary: botao,
      colorInfo: botao,
      colorLink: destaque,
      colorBgBase: fundo,
      colorTextBase: texto,
      colorText: texto,
      colorBgContainer: fundo,
      colorBorder: "var(--cor-borda)",
      colorBorderSecondary: "var(--cor-borda-suave)",
      colorSplit: "var(--cor-borda-suave)",
      borderRadius: visual === "colorida" ? 12 : 8,
      fontSize: 15,
      fontFamily: "var(--fonte-texto)",
    },
    components: {
      Button: {
        fontWeight: 600,
        primaryShadow: "none",
        defaultShadow: "none",
      },
      Tabs: {
        itemSelectedColor: destaque,
        itemHoverColor: destaque,
        itemActiveColor: destaque,
        inkBarColor: destaque,
      },
      Layout: {
        bodyBg: "var(--cor-fundo-pagina)",
        headerBg: "var(--cor-cabecalho)",
        footerBg: "var(--cor-rodape)",
      },
    },
  };
}
