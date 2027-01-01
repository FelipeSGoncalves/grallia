package ifpr.edu.br.mooc.notificacoes.service;

import ifpr.edu.br.mooc.usuarios.InactivityMailer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Aviso de que a conta será apagada por falta de uso.
 */
@Service
@RequiredArgsConstructor
public class InactivityEmail implements InactivityMailer {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final EmailService emailService;
    private final EmailLayout layout;

    @Value("${brand.name}")
    private String brandName;

    @Override
    public boolean isEnabled() {
        return emailService.isEnabled();
    }

    @Override
    public void sendNotice(String email, LocalDate deletionDate, String loginLink) {
        String date = deletionDate.format(DATE);
        String text = """
                Olá!

                Faz quase 2 anos que você não entra na sua conta na %s. Ela será apagada a partir de %s, junto com os \
                seus cursos e certificados.

                Para manter a conta, é só entrar nela antes dessa data:
                %s

                Se não quiser mais a conta, não precisa fazer nada. Antes, baixe os certificados que quiser guardar.
                """.formatted(brandName, date, loginLink);
        String html = layout.html(
                "Faz quase 2 anos que você não entra na sua conta. Ela será apagada a partir de <strong>%s</strong>, "
                        .formatted(date) + "junto com os seus cursos e certificados.",
                "Entrar e manter a conta",
                loginLink,
                "Para manter a conta, é só entrar nela antes dessa data.",
                "Se não quiser mais a conta, não precisa fazer nada. Antes, baixe os certificados que quiser guardar."
        );
        emailService.send(email, "Sua conta na " + brandName + " será apagada em " + date, text, html);
    }
}
