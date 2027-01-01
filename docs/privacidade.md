# Privacidade e termos de uso

As páginas `/privacidade` e `/termos` ficam em `frontend/src/app/(public)`. Elas descrevem a instalação oficial da Grallia. Quem instala a plataforma responde pelos próprios dados: leia os dois textos e ajuste o que for diferente antes de abrir o site, como os serviços usados e os prazos.

## Responsável e contato

Preencha `PRIVACY_CONTROLLER` (nome da pessoa ou instituição) e `PRIVACY_EMAIL` no `.env` e rode `docker compose up --build -d`. Os valores entram no site durante o build. Sem eles, as páginas mostram um aviso.

## Mudança nos textos

1. Edite a página.
2. Se a mudança for importante, troque a versão em `frontend/src/lib/legal.ts` e em `LegalDocuments.java`. Um teste confere se são iguais.
3. Avise as pessoas antes de a mudança valer.

O cadastro guarda a versão aceita e a data (`termos_versao` e `termos_aceitos_em`). O sistema ainda não pede um novo aceite a quem já tem conta.

## O que a política promete

Se o sistema mudar, confira se continua verdade:

| Promessa | Onde |
|---|---|
| Registros sem nome, e-mail nem IP | `PublicExposureTest` cobre o cadastro e o login |
| IP usado por até uma hora, só em memória | `LoginAttemptService` e `RegistrationAttemptService` |
| Um único cookie, de até 12 horas | `AuthCookieService` e `JwtUtils` |
| Cópia dos dados e exclusão completa da conta | `AccountService`, com testes em `AccountFlowTest` |
| Conta sem uso apagada em 2 anos, com aviso 30 dias antes | `InactiveAccountService`. Só funciona com o [envio de e-mails](email.md) ligado |
| Correção do nome a pedido | Página Pessoas, no painel |
| Cópias de segurança por até 30 dias | Rotina de backup do servidor |
| Resposta em até 15 dias | Quem atende o e-mail de contato |
