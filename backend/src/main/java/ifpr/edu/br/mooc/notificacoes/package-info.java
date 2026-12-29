/**
 * Envio e texto dos e-mails.
 * <p>
 * Nenhum outro pacote usa este módulo: quem precisa enviar um e-mail define uma interface, e ele a implementa.
 * Regras em docs/modulos.md.
 */
@ApplicationModule(displayName = "Notificações", allowedDependencies = "usuarios")
package ifpr.edu.br.mooc.notificacoes;

import org.springframework.modulith.ApplicationModule;
