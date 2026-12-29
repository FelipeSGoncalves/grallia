"use client";

import { Button, Drawer, Layout } from "antd";
import { MenuOutlined } from "@ant-design/icons";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState } from "react";
import styles from "./HeaderPublic.module.css";
import BrandLogo from "@/components/brand/BrandLogo";
import ThemeToggle from "@/components/visual/ThemeToggle";
import { useAuth } from "@/hooks/useAuth";

const menuItems = [
  { key: "/catalogo", label: "Cursos" },
  { key: "/verificar-certificado", label: "Verificar certificado" },
];

export default function HeaderPublic() {
  const pathname = usePathname();
  const { user } = useAuth();
  const [isDrawerOpen, setIsDrawerOpen] = useState(false);

  const selectedKey = menuItems.find(item => pathname.startsWith(item.key))?.key;
  const closeDrawer = () => setIsDrawerOpen(false);

  const renderAccount = (inDrawer: boolean) => {
    const size = inDrawer ? "large" : "middle";
    if (user) {
      return (
        <Link href={user.role === "ADMIN" ? "/adm/dashboard" : "/aluno/dashboard"} onClick={closeDrawer}>
          <Button type="primary" block={inDrawer} size={size}>Meu painel</Button>
        </Link>
      );
    }
    return (
      <>
        <Link href="/auth/login" onClick={closeDrawer}>
          <Button type={inDrawer ? "default" : "text"} className={inDrawer ? undefined : styles.loginButton} block={inDrawer} size={size}>Entrar</Button>
        </Link>
        <Link href="/auth/cadastro" onClick={closeDrawer}>
          <Button type="primary" block={inDrawer} size={size}>Criar conta</Button>
        </Link>
      </>
    );
  };

  return (
    <Layout.Header className={styles.header}>
      <div className={styles.container}>
        <Link href="/" aria-label="Página inicial" className={styles.logoWrapper}>
          <BrandLogo priority />
        </Link>

        <nav className={styles.desktopNav}>
          {menuItems.map(item => (
            <Link key={item.key} href={item.key} className={`${styles.navLink} ${selectedKey === item.key ? styles.active : ''}`}>
              {item.label}
            </Link>
          ))}
        </nav>

        <div className={styles.actions}>
          <ThemeToggle className={styles.iconButton} />
          <div className={styles.buttonGroup}>{renderAccount(false)}</div>
          <button type="button" className={`${styles.iconButton} ${styles.mobileToggle}`} onClick={() => setIsDrawerOpen(true)} aria-label="Abrir menu">
            <MenuOutlined />
          </button>
        </div>

        <Drawer title="Menu" placement="right" width="min(320px, 85vw)" onClose={closeDrawer} open={isDrawerOpen}>
          <nav className={styles.drawerNav}>
            {menuItems.map(item => (
              <Link key={item.key} href={item.key} className={styles.drawerLink} onClick={closeDrawer}>
                {item.label}
              </Link>
            ))}
          </nav>
          <div className={styles.drawerButtons}>{renderAccount(true)}</div>
        </Drawer>
      </div>
    </Layout.Header>
  );
}
