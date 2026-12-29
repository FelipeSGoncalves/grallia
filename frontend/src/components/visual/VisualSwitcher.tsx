"use client";

import { useVisual, Visual } from "@/lib/visual";

import styles from "./VisualSwitcher.module.css";

const options: { value: Visual; label: string }[] = [
  { value: "sobria", label: "Sóbria" },
  { value: "colorida", label: "Colorida" },
];

/** Troca entre as duas versões do visual. Existe só durante a avaliação: sai quando uma for escolhida. */
export default function VisualSwitcher() {
  const { visual, setVisual } = useVisual();

  return (
    <div className={styles.switcher} role="group" aria-label="Versão do visual em avaliação">
      {options.map(({ value, label }) => (
        <button key={value} type="button" aria-pressed={visual === value} onClick={() => setVisual(value)}>
          {label}
        </button>
      ))}
    </div>
  );
}
