package ifpr.edu.br.mooc.usuarios;

import java.time.Duration;

/**
 * E-mails do cadastro. Quem implementa é o módulo de notificações, para as contas não dependerem dele.
 */
public interface RegistrationMailer {

    /**
     * Falso quando a plataforma não tem um e-mail configurado. Nesse caso, o cadastro não pede confirmação.
     */
    boolean isEnabled();

    void sendConfirmation(String email, String link, Duration validity);

    /**
     * Para quem tenta se cadastrar com um e-mail que já tem conta. A tela não conta isso a ninguém.
     */
    void sendAlreadyRegistered(String email, String resetLink);
}
