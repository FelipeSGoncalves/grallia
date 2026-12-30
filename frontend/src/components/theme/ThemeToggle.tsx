"use client";

import { MoonOutlined, SunOutlined } from "@ant-design/icons";

import { useTheme } from "@/lib/theme";

type ThemeToggleProps = {
  className?: string;
  labelClassName?: string;
};

export default function ThemeToggle({ className, labelClassName }: ThemeToggleProps) {
  const { tema, setTema } = useTheme();
  const dark = tema === "escuro";
  const label = dark ? "Tema claro" : "Tema escuro";

  return (
    <button type="button" className={className} title={label} aria-label={label} onClick={() => setTema(dark ? "claro" : "escuro")}>
      {dark ? <SunOutlined /> : <MoonOutlined />}
      {labelClassName && <span className={labelClassName}>{label}</span>}
    </button>
  );
}
