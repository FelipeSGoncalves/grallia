package ifpr.edu.br.mooc.notificacoes.service;

import ifpr.edu.br.mooc.exceptions.base.ServiceUnavailableException;
import ifpr.edu.br.mooc.notificacoes.dto.EmailStatusResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

/**
 * Mensagem que o administrador envia a si mesmo para conferir a configuração.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TestEmail {

    private final EmailService emailService;
    private final EmailLayout layout;

    @Value("${brand.name}")
    private String brandName;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    public EmailStatusResponse status() {
        return emailService.isEnabled()
                ? new EmailStatusResponse(true, emailService.sender())
                : new EmailStatusResponse(false, null);
    }

    public void send(String email) {
        if (!emailService.isEnabled()) {
            throw new ServiceUnavailableException("O envio de e-mails não está configurado no servidor.");
        }
        String text = """
                Olá!

                O envio de e-mails da %s está funcionando. Este link deve abrir o site:
                %s
                """.formatted(brandName, frontendBaseUrl);
        String html = layout.html(
                "O envio de e-mails está funcionando.",
                "Abrir o site",
                frontendBaseUrl,
                "O botão deve abrir o site no endereço que os alunos usam.",
                "Você recebeu esta mensagem porque pediu um teste no painel de administração."
        );
        try {
            emailService.send(email, "Teste de e-mail da " + brandName, text, html);
        } catch (MailAuthenticationException e) {
            log.error("E-mail de teste: o servidor recusou o usuário ou a senha. {}", e.getMessage());
            throw new ServiceUnavailableException("O servidor de e-mail recusou o usuário ou a senha. Confira o .env.");
        } catch (MailException e) {
            log.error("E-mail de teste: falha no envio. {}", e.getMessage());
            throw new ServiceUnavailableException("Não foi possível enviar. O motivo está no log do backend.");
        }
    }
}
