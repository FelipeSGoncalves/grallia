"use client";

import { createContext, ReactNode, useContext, useEffect, useState } from "react";
import { App, ConfigProvider } from "antd";

import { getTheme } from "./antd-theme";

export type Visual = "sobria" | "colorida";
export type Tema = "claro" | "escuro";

// Roda antes da primeira pintura, para a página não piscar na versão errada
export const visualScript = `(function(){var d=document.documentElement,v,t;try{v=localStorage.getItem("visual");t=localStorage.getItem("tema")}catch(e){}
d.dataset.visual=v==="colorida"?v:"sobria";
d.dataset.tema=t==="escuro"||t==="claro"?t:matchMedia("(prefers-color-scheme: dark)").matches?"escuro":"claro"})()`;

interface VisualContextType {
  visual: Visual;
  tema: Tema;
  setVisual: (visual: Visual) => void;
  setTema: (tema: Tema) => void;
}

const VisualContext = createContext<VisualContextType>({
  visual: "sobria",
  tema: "claro",
  setVisual: () => {},
  setTema: () => {},
});

function save(key: "visual" | "tema", value: string) {
  document.documentElement.dataset[key] = value;
  try {
    localStorage.setItem(key, value);
  } catch {
    // Sem armazenamento (ex.: navegação restrita), a escolha vale só até recarregar a página
  }
}

export function VisualProvider({ children }: { children: ReactNode }) {
  const [visual, setVisual] = useState<Visual>("sobria");
  const [tema, setTema] = useState<Tema>("claro");

  useEffect(() => {
    const { dataset } = document.documentElement;
    setVisual(dataset.visual === "colorida" ? "colorida" : "sobria");
    setTema(dataset.tema === "escuro" ? "escuro" : "claro");
  }, []);

  const value: VisualContextType = {
    visual,
    tema,
    setVisual: (next) => {
      save("visual", next);
      setVisual(next);
    },
    setTema: (next) => {
      save("tema", next);
      setTema(next);
    },
  };

  return (
    <VisualContext.Provider value={value}>
      <ConfigProvider theme={getTheme(visual, tema)}>
        <App>{children}</App>
      </ConfigProvider>
    </VisualContext.Provider>
  );
}

export const useVisual = () => useContext(VisualContext);
