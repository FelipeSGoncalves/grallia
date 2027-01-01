package ifpr.edu.br.mooc.notificacoes.service;

import ifpr.edu.br.mooc.usuarios.PasswordResetMailer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * E-mail com o link para criar uma nova senha.
 */
@Service
@RequiredArgsConstructor
public class PasswordResetEmail implements PasswordResetMailer {

    private final EmailService emailService;
    private final EmailLayout layout;

    @Value("${brand.name}")
    private String brandName;

    @Override
    public boolean isEnabled() {
        return emailService.isEnabled();
    }

    @Override
    public void sendLink(String email, String link, Duration validity) {
        emailService.send(email, "Crie uma nova senha na " + brandName,
                textBody(email, link, validity), htmlBody(email, link, validity));
    }

    // O nome do usuário fica fora do e-mail: qualquer pessoa pode cadastrar o endereço de outra com um texto no nome
    private String textBody(String email, String link, Duration validity) {
        return """
                Olá!

                Recebemos um pedido para criar uma nova senha para a conta %s na %s.

                Abra este link para escolher a nova senha. Ele vale por %d minutos e só funciona uma vez:
                %s

                Se não foi você, ignore este e-mail. Sua senha continua a mesma.
                """.formatted(email, brandName, validity.toMinutes(), link);
    }

    private String htmlBody(String email, String link, Duration validity) {
        return layout.html(
                "Recebemos um pedido para criar uma nova senha para a conta <strong>%s</strong>."
                        .formatted(EmailLayout.escape(email)),
                "Criar nova senha",
                link,
                "O link vale por %d minutos e só funciona uma vez.".formatted(validity.toMinutes()),
                "Se não foi você, ignore este e-mail. Sua senha continua a mesma."
        );
    }
}
