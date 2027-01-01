# Módulos do backend

O backend é uma única aplicação, com um único banco, dividida em módulos por assunto. Cada módulo é um pacote em `ifpr.edu.br.mooc`, com `@ApplicationModule` no `package-info.java`. Fora dos módulos fica só o que serve a todos: a paginação (`dto/pageable`), os erros (`exceptions`) e a leitura do JSON (`config`).

| Módulo | Responsável por | Pode usar |
|---|---|---|
| `certificados` | Solicitação, assinatura, PDF e verificação | `aprendizagem`, `catalogo`, `usuarios` |
| `aprendizagem` | Inscrição, progresso e conclusão | `catalogo`, `usuarios` |
| `catalogo` | Cursos, aulas, áreas e campi | `usuarios` |
| `usuarios` | Contas, login, perfis e segurança das rotas | Nenhum |
| `notificacoes` | E-mails | `usuarios` |

## Regras

- Um módulo só pode usar as classes que estão na raiz do pacote do outro. Os subpacotes (`service`, `repository`...) são internos.
- Não pode haver círculo: se `certificados` usa `aprendizagem`, `aprendizagem` não usa `certificados`.
- Para avisar um módulo que não pode usar, publique um evento. Para pedir algo a ele, defina uma interface, e ele a implementa.

O teste `ModulesTest` confere as regras com o [Spring Modulith](https://docs.spring.io/spring-modulith/reference/2.1/verification.html) e falha se alguma for quebrada. O Modulith só enxerga os pacotes que são módulos. Por isso, um segundo teste garante que o código compartilhado não use os módulos.

## Inscrições vistas de fora

- **Outros módulos** consultam as inscrições por `EnrollmentLookup`. Só `aprendizagem` altera uma inscrição.
- **O catálogo** mostra a inscrição e o progresso do aluno em cada curso, mas não pode usar `aprendizagem`. Por isso, ele define a interface `CourseEnrollments`, e `aprendizagem` a implementa.
- **Ao excluir uma aula**, `LessonService` publica `LessonDeletedEvent`, e `aprendizagem` apaga o progresso dela na mesma transação.
- **Na lista por popularidade**, `aprendizagem` informa o número de inscritos, e `CourseService` ordena os cursos na memória. Isso serve para centenas de cursos. Com milhares, vale guardar o número de inscritos na tabela `curso`.

Os outros módulos consultam os cursos por `CourseLookup`. Só `catalogo` altera um curso.

## Quem está usando a plataforma

- **Para saber quem fez a requisição**, os outros módulos usam `CurrentUserService`.
- **Para consultar uma conta**, usam `UserLookup`. Só `usuarios` altera uma conta.
- **O professor também é aluno:** `UserRole.grantedRoles` dá a ele os dois perfis nas rotas.
- **No pedido de professor**, a área vem do catálogo, que `usuarios` não pode usar. Por isso, `usuarios` define a interface `TeachingAreas`, e `catalogo` a implementa.
- **Quem vê e altera cada curso** é decidido em `CourseAccessService`, em `catalogo`. Toda alteração de curso ou aula passa por ele.
- **Ao criar uma rota pública**, inclua o endereço em `SecurityConfig`, em `usuarios`. Sem isso, a rota exige login.

O `ModulesTest` não enxerga consultas SQL. Um módulo não deve ler a tabela de outro em uma consulta nativa.

## Dados pessoais

- **Ao excluir uma conta**, o banco apaga o que é da pessoa (migration V14). `AccountService` publica `UserDeletedEvent` antes, e `catalogo` tira o nome do professor dos cursos.
- **No arquivo com os dados da pessoa**, cada módulo entrega a própria parte implementando `PersonalDataSource`, de `usuarios`. Um módulo que passe a guardar dados de pessoas precisa fazer o mesmo e incluir a exclusão em cascata.

## Conclusão do curso e certificado

Ao concluir um curso, `LessonProgressService` publica `CourseCompletedEvent`, e o módulo `certificados` abre a solicitação. Isso acontece na mesma transação: se a solicitação falhar, a conclusão também é desfeita.

A lista de cursos concluídos com o status do certificado também fica em `certificados`, mas mantém o endereço `/enrollments/courses-with-certificate-status`.

## E-mails

`usuarios` define as interfaces `RegistrationMailer`, `PasswordResetMailer` e `InactivityMailer`, e `notificacoes` as implementa com o texto e o envio dos links de cadastro e de nova senha e do aviso de conta sem uso. Não é um evento porque a tela precisa saber na hora se o e-mail está ligado.

Para enviar um e-mail novo, siga um dos dois caminhos: reagir a um evento do outro módulo ou implementar uma interface dele. Se for um módulo novo, inclua-o em `allowedDependencies` de `notificacoes`.
