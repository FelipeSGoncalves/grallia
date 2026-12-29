package ifpr.edu.br.mooc.usuarios;

import java.time.Duration;

/**
 * Envio do link de nova senha. Quem implementa é o módulo de notificações, para as contas não dependerem dele.
 */
public interface PasswordResetMailer {

    /**
     * Falso quando a plataforma não tem um e-mail configurado.
     */
    boolean isEnabled();

    void sendLink(String email, String link, Duration validity);
}
