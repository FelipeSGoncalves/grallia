# Requisitos e regras de negócio

## Escopo

Aplicação web com:

- **Autenticação:** cadastro de alunos maiores de 18 anos, login e logout com JWT (expira em 12 h) e senhas com hash BCrypt.
- **Perfis:** Aluno, Professor e Administrador, com controle de acesso por perfil (*roles*).
- **Cursos:** catálogo público, página de detalhes e inscrição aberta, sem inscrições duplicadas.
- **Professores:** criam e cuidam dos próprios cursos, que só entram no catálogo depois da aprovação do Administrador.
- **Progresso:** salvo automaticamente por aula. A aula é concluída ao assistir pelo menos 80% do vídeo, e o curso é concluído quando todas as aulas forem concluídas.
- **Certificados:** PDF com QR Code e metadados assinados (SHA-256 + RSA). Detalhes em [certificados.md](certificados.md).
- **Painel administrativo:** cursos, aulas, áreas de conhecimento, campi e solicitações de certificado.
- **Arquitetura:** API REST + SPA responsiva, com banco PostgreSQL.

## Requisitos funcionais

| Código | Descrição |
|---|---|
| RF01 | O sistema deve permitir o cadastro de alunos com nome completo, data de nascimento, e-mail e senha. O usuário Administrador não é cadastrado pela interface: ele é criado na inicialização do sistema (*seed*). |
| RF02 | O Administrador deve manter cursos com: nome, descrição, área de conhecimento, campus de origem (opcional), visibilidade, nome do professor, miniatura (*thumbnail*) e carga horária. |
| RF03 | O Administrador deve manter aulas com: título, descrição, URL do vídeo e ordem dentro do curso. |
| RF04 | O sistema deve exibir uma página pública com o catálogo de cursos visíveis. |
| RF05 | O catálogo deve ter busca por título e filtros por área de conhecimento, popularidade, data de lançamento e carga horária. |
| RF06 | O sistema deve exibir ao Aluno os cursos em que ele está inscrito. |
| RF07 | O sistema deve exibir a página de detalhes do curso: nome, descrição, professor, miniatura, carga horária e lista de aulas. |
| RF08 | O Aluno deve poder se inscrever em cursos visíveis. |
| RF09 | O sistema deve oferecer um player de vídeo para cada aula. |
| RF10 | O sistema deve marcar a aula como concluída automaticamente quando o aluno atingir 80% do tempo do vídeo. |
| RF11 | Quando todas as aulas forem concluídas, o sistema deve marcar o curso como concluído automaticamente. |
| RF12 | O sistema deve registrar a data e hora de conclusão do curso. |
| RF13 | O Aluno deve poder consultar os certificados dos cursos concluídos. |
| RF14 | O Administrador deve poder aprovar ou reprovar as solicitações de certificado quando a aprovação automática estiver desativada. |
| RF15 | O sistema deve emitir o certificado em PDF para o aluno que concluir o curso (conteúdo em [certificados.md](certificados.md)). |
| RF16 | O Aluno deve poder baixar os certificados dos cursos concluídos. |
| RF17 | O painel administrativo deve permitir cadastrar áreas de conhecimento e campi e ativar ou desativar a aprovação automática de certificados. |
| RF18 | O painel administrativo deve exibir: usuários cadastrados, certificados emitidos, solicitações pendentes e configurações da plataforma. |
| RF19 | O usuário deve poder fazer login com e-mail e senha. |
| RF20 | O usuário autenticado deve poder fazer logout. |
| RF21 | O sistema deve ter uma página inicial pública que explique o que é um MOOC e mostre um carrossel com os principais cursos. |
| RF22 | O sistema deve ter um painel do Aluno com duas seções: cursos em andamento e cursos sugeridos. |
| RF23 | O sistema deve ter uma página pública para verificar a autenticidade de um certificado pelo código ou pelo upload do PDF. |
| RF24 | O usuário deve poder criar uma nova senha por um link enviado ao seu e-mail, quando o envio de e-mails estiver configurado. |
| RF25 | O Aluno deve poder pedir o perfil de Professor, com formação, área em que quer ensinar, experiência, proposta do primeiro curso e, se tiver, o link do Lattes, LinkedIn ou site. O Administrador aprova ou recusa o pedido e pode retirar o perfil depois. |
| RF26 | O Professor deve poder criar cursos e aulas e enviá-los para aprovação. |
| RF27 | O Administrador deve poder aprovar um curso, o que o publica, ou devolvê-lo ao Professor com o motivo. |
| RF28 | O usuário deve poder baixar uma cópia dos próprios dados e excluir a conta. |
| RF29 | O Administrador deve poder buscar alunos e professores, corrigir o nome e suspender ou reativar a conta deles. |
| RF30 | O Administrador deve poder ver se o envio de e-mails está configurado e enviar um teste para o próprio e-mail. |

## Requisitos não funcionais

| Código | Descrição |
|---|---|
| RNF01 | As senhas devem ser armazenadas com hash BCrypt. |
| RNF02 | O banco de dados deve ser PostgreSQL, com versionamento do esquema por migrations (Flyway). |
| RNF03 | A comunicação entre cliente e servidor deve seguir o estilo REST. |
| RNF04 | O sistema deve montar uma string canônica com os dados essenciais do certificado, calcular seu hash SHA-256 e assiná-lo com a chave privada RSA (`SHA256withRSA`, 2048 bits). |
| RNF05 | A interface deve ser responsiva para celular e computador. |

## Regras de negócio

| Código | RF | Regra |
|---|---|---|
| RN01 | RF08 | Somente usuários com perfil Aluno ou Professor podem se inscrever em cursos. O Professor não pode se inscrever no próprio curso. |
| RN02 | RF08 | O Aluno só pode se inscrever uma vez em cada curso. |
| RN03 | RF10, RF11 | O curso só é marcado como concluído depois que todas as aulas forem concluídas. |
| RN04 | RF10 | A aula é concluída ao atingir no mínimo 80% do tempo de reprodução. O servidor confere o tempo assistido e recusa a conclusão antes disso. |
| RN05 | RF13–RF16 | O certificado só é emitido para cursos 100% concluídos e com solicitação aprovada. |
| RN06 | RF15 | Cada certificado tem um código único (UUID), que não é reaproveitado. |
| RN07 | RF01 | O aluno precisa ter 18 anos ou mais. O sistema não pede CPF. O nome, que sai no certificado, só é definido no cadastro. |
| RN08 | RF01 | O e-mail precisa ter formato válido e ser único no sistema. |
| RN09 | RF01 | A senha deve ter no mínimo 8 caracteres, com pelo menos uma letra maiúscula, uma minúscula e um número. |
| RN10 | RF17, RF18 | O painel administrativo só é acessível ao perfil Administrador. |
| RN11 | RF10 | O progresso do curso é calculado a partir das aulas concluídas. |
| RN12 | RF15 | Os dados dos certificados emitidos são mantidos enquanto a conta existir. A exclusão da conta também os apaga, mas o PDF continua válido na verificação por arquivo. |
| RN13 | RF19 | A sessão autenticada expira após 12 horas. |
| RN14 | RF12 | O sistema registra a data e hora de inscrição e de conclusão do curso. |
| RN15 | RF12 | A data de conclusão é gravada uma única vez, quando o curso é concluído, e não pode ser editada. |
| RN16 | RF09 | Os vídeos das aulas ficam no YouTube, como públicos ou não listados, e sem restrição de direitos autorais. |
| RN17 | RF11 | Aulas adicionadas depois que o Aluno concluiu o curso não desfazem a conclusão nem invalidam o certificado. |
| RN18 | RF24 | O link de nova senha vale por 30 minutos e só pode ser usado uma vez. Trocar a senha encerra as sessões abertas. |
| RN19 | RF26 | O Professor só vê e altera os cursos dele. O nome do professor no curso é o da conta no momento da criação. |
| RN20 | RF26, RF27 | Um curso só fica visível depois de aprovado. Para ser enviado, ele precisa ter pelo menos uma aula. |
| RN21 | RF26 | Enquanto o curso está em análise, o Professor não pode alterá-lo, mas pode cancelar o envio. |
| RN22 | RF26 | Depois da aprovação, o Professor altera aulas, descrição, área, campus e miniatura sem nova aprovação. Nome e carga horária, que saem no certificado, só mudam pelo Administrador. |
| RN23 | RF25 | Se o perfil de Professor for retirado, os cursos dele continuam como estão e ficam com o Administrador. |
| RN24 | RF01 | O cadastro exige o aceite da versão atual dos termos de uso. O sistema guarda a versão e a data. |
| RN25 | RF28 | Excluir a conta e trocar o e-mail exigem a senha atual. Os cursos do professor excluído ficam com o Administrador, sem o nome dele. A conta de Administrador não pode ser excluída. |
| RN26 | RF01 | Com o envio de e-mails ligado, a conta só é criada depois que a pessoa abre o link enviado e digita a senha do cadastro. O link vale por 24 horas. A tela não revela se o e-mail já tem conta. |
| RN27 | RF01 | A conta de Aluno ou Professor que fica 2 anos sem uso é apagada. A pessoa é avisada por e-mail pelo menos 30 dias antes, e entrar na conta cancela a exclusão. Contas suspensas e de Administrador ficam de fora. Sem o envio de e-mails, nada é apagado. |
