// Termos de uso e política de privacidade. O responsável e o contato vêm do .env (PRIVACY_CONTROLLER e
// PRIVACY_EMAIL na raiz do projeto). Veja docs/privacidade.md.
export const legal = {
  // Mude ao alterar os textos, junto com LegalDocuments.java no backend
  version: "2027-01-01",
  versionLabel: "1º de janeiro de 2027",
  controller: process.env.NEXT_PUBLIC_PRIVACY_CONTROLLER || "",
  email: process.env.NEXT_PUBLIC_PRIVACY_EMAIL || "",
};
