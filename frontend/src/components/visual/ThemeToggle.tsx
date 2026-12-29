"use client";

import { MoonOutlined, SunOutlined } from "@ant-design/icons";

import { useVisual } from "@/lib/visual";

type ThemeToggleProps = {
  className?: string;
  labelClassName?: string;
};

export default function ThemeToggle({ className, labelClassName }: ThemeToggleProps) {
  const { tema, setTema } = useVisual();
  const dark = tema === "escuro";
  const label = dark ? "Tema claro" : "Tema escuro";

  return (
    <button type="button" className={className} title={label} aria-label={label} onClick={() => setTema(dark ? "claro" : "escuro")}>
      {dark ? <SunOutlined /> : <MoonOutlined />}
      {labelClassName && <span className={labelClassName}>{label}</span>}
    </button>
  );
}
