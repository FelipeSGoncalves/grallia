"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { ComponentType, ReactNode, useEffect, useState } from "react";
import { LogoutOutlined, MenuFoldOutlined, MenuUnfoldOutlined } from "@ant-design/icons";

import BrandLogo from "@/components/brand/BrandLogo";
import ThemeToggle from "@/components/visual/ThemeToggle";
import { logout } from "@/services/authService";

import styles from "./AppShell.module.css";

export type NavItem = {
  name: string;
  /** Nome curto para o menu do celular */
  shortName?: string;
  Icon: ComponentType;
  path: string;
};

type AppShellProps = {
  navItems: NavItem[];
  children: ReactNode;
};

/**
 * Estrutura das áreas logadas. Cada tipo de usuário passa os próprios itens de menu.
 * No computador, o menu fica na lateral; no celular, os itens vão para uma barra embaixo.
 */
export default function AppShell({ navItems, children }: AppShellProps) {
  const pathname = usePathname();
  const [collapsed, setCollapsed] = useState(false);

  useEffect(() => {
    setCollapsed(window.innerWidth < 992);
  }, []);

  return (
    <div className={styles.shell}>
      <aside className={`${styles.sidebar} ${collapsed ? styles.collapsed : ""}`}>
        <Link href="/" className={styles.logo} aria-label="Página inicial">
          <BrandLogo priority />
        </Link>

        <nav className={styles.nav} aria-label="Menu principal">
          {navItems.map(({ name, shortName, Icon, path }) => {
            const isActive = pathname.startsWith(path);
            return (
              <Link
                key={path}
                href={path}
                title={name}
                className={`${styles.item} ${isActive ? styles.active : ""}`}
                aria-current={isActive ? "page" : undefined}
              >
                <Icon />
                <span className={styles.text}>{name}</span>
                <span className={styles.shortText}>{shortName ?? name}</span>
              </Link>
            );
          })}
        </nav>

        <div className={styles.footer}>
          <ThemeToggle className={styles.item} labelClassName={styles.text} />
          <button type="button" className={styles.item} title="Sair" aria-label="Sair" onClick={() => logout()}>
            <LogoutOutlined />
            <span className={styles.text}>Sair</span>
          </button>
          <button
            type="button"
            className={`${styles.item} ${styles.collapse}`}
            title={collapsed ? "Expandir menu" : "Recolher menu"}
            aria-label={collapsed ? "Expandir menu" : "Recolher menu"}
            onClick={() => setCollapsed(!collapsed)}
          >
            {collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
            <span className={styles.text}>Recolher</span>
          </button>
        </div>
      </aside>

      <main className={styles.main}>{children}</main>
    </div>
  );
}
