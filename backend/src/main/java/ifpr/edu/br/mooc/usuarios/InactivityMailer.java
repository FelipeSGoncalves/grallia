package ifpr.edu.br.mooc.usuarios;

import java.time.LocalDate;

/**
 * Aviso de que a conta será apagada por falta de uso. Quem implementa é o módulo de notificações, para as contas não
 * dependerem dele.
 */
public interface InactivityMailer {

    boolean isEnabled();

    void sendNotice(String email, LocalDate deletionDate, String loginLink);
}
