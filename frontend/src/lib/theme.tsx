"use client";

import { createContext, ReactNode, useContext, useEffect, useState } from "react";
import { App, ConfigProvider } from "antd";

import { getTheme } from "./antd-theme";

export type Tema = "claro" | "escuro";

// Roda antes da primeira pintura, para a página não piscar no tema errado.
// Sem escolha salva, segue a preferência do aparelho
export const themeScript = `(function(){var t;try{t=localStorage.getItem("tema")}catch(e){}
document.documentElement.dataset.tema=t==="escuro"||t==="claro"?t:matchMedia("(prefers-color-scheme: dark)").matches?"escuro":"claro"})()`;

interface ThemeContextType {
  tema: Tema;
  setTema: (tema: Tema) => void;
}

const ThemeContext = createContext<ThemeContextType>({ tema: "claro", setTema: () => {} });

export function ThemeProvider({ children }: { children: ReactNode }) {
  const [tema, setTema] = useState<Tema>("claro");

  useEffect(() => {
    setTema(document.documentElement.dataset.tema === "escuro" ? "escuro" : "claro");
  }, []);

  const changeTema = (next: Tema) => {
    document.documentElement.dataset.tema = next;
    try {
      localStorage.setItem("tema", next);
    } catch {
      // Sem armazenamento (ex.: navegação restrita), a escolha vale só até recarregar a página
    }
    setTema(next);
  };

  return (
    <ThemeContext.Provider value={{ tema, setTema: changeTema }}>
      <ConfigProvider theme={getTheme(tema)}>
        <App>{children}</App>
      </ConfigProvider>
    </ThemeContext.Provider>
  );
}

export const useTheme = () => useContext(ThemeContext);
