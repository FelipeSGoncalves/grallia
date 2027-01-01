package ifpr.edu.br.mooc.notificacoes.service;

import ifpr.edu.br.mooc.usuarios.RegistrationMailer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * E-mails do cadastro. O nome da pessoa fica fora deles, pelo mesmo motivo do e-mail de nova senha.
 */
@Service
@RequiredArgsConstructor
public class RegistrationEmail implements RegistrationMailer {

    private final EmailService emailService;
    private final EmailLayout layout;

    @Value("${brand.name}")
    private String brandName;

    @Override
    public boolean isEnabled() {
        return emailService.isEnabled();
    }

    @Override
    public void sendConfirmation(String email, String link, Duration validity) {
        String text = """
                Olá!

                Falta só confirmar o seu e-mail para criar a conta na %s.

                Abra este link e digite a senha que você escolheu. Ele vale por %d horas:
                %s

                Se não foi você, ignore este e-mail. Nenhuma conta será criada, e os dados do cadastro serão apagados.
                """.formatted(brandName, validity.toHours(), link);
        String html = layout.html(
                "Falta só confirmar o seu e-mail para criar a conta. Abra o link e digite a senha que você escolheu.",
                "Confirmar e-mail",
                link,
                "O link vale por %d horas.".formatted(validity.toHours()),
                "Se não foi você, ignore este e-mail. Nenhuma conta será criada, e os dados do cadastro serão apagados."
        );
        emailService.send(email, "Confirme o seu e-mail na " + brandName, text, html);
    }

    @Override
    public void sendAlreadyRegistered(String email, String resetLink) {
        String text = """
                Olá!

                Recebemos um cadastro na %s com este e-mail, mas ele já tem uma conta. Nada mudou nela.

                Se foi você e não lembra a senha, crie uma nova aqui:
                %s

                Se não foi você, ignore este e-mail.
                """.formatted(brandName, resetLink);
        String html = layout.html(
                "Recebemos um cadastro com este e-mail, mas ele já tem uma conta. Nada mudou nela.",
                "Criar nova senha",
                resetLink,
                "Se foi você e lembra a senha, é só entrar.",
                "Se não foi você, ignore este e-mail."
        );
        emailService.send(email, "Você já tem uma conta na " + brandName, text, html);
    }
}
