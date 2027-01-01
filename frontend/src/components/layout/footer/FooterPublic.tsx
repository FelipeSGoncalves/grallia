"use client";

import { Layout } from "antd";
import Link from "next/link";
import styles from "./FooterPublic.module.css";
import BrandLogo from "@/components/brand/BrandLogo";
import { brand } from "@/lib/brand";

export default function FooterPublic() {
  return (
    <Layout.Footer className={styles.footer}>
      <div className={styles.container}>
        <div className={styles.brand}>
          <BrandLogo />
          <p>{brand.description}</p>
        </div>
        <nav className={styles.links} aria-label="Rodapé">
          <Link href="/catalogo">Cursos</Link>
          <Link href="/verificar-certificado">Verificar certificado</Link>
          <Link href="/termos">Termos de uso</Link>
          <Link href="/privacidade">Privacidade</Link>
          <a href={brand.sourceUrl} target="_blank" rel="noopener noreferrer">Código-fonte</a>
        </nav>
        <p className={styles.copyright}>
          © {new Date().getFullYear()} {brand.name}. Software livre sob a licença AGPL-3.0.
        </p>
      </div>
    </Layout.Footer>
  );
}
