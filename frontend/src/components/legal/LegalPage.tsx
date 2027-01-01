import { legal } from "@/lib/legal";

import styles from "./LegalPage.module.css";

export default function LegalPage({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className={styles.wrapper}>
      <article className={styles.article}>
        <h1>{title}</h1>
        <p className={styles.date}>Versão de {legal.versionLabel}</p>
        {(!legal.controller || !legal.email) && (
          <p className={styles.missing}>
            Esta instalação ainda não informou quem responde pelos dados pessoais.
          </p>
        )}
        {children}
      </article>
    </div>
  );
}

export function PrivacyEmail() {
  return legal.email ? <a href={`mailto:${legal.email}`}>{legal.email}</a> : <>o e-mail de contato</>;
}
