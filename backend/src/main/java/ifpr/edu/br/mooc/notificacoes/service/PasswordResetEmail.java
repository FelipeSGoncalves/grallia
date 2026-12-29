package ifpr.edu.br.mooc.notificacoes.service;

import ifpr.edu.br.mooc.usuarios.PasswordResetMailer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.time.Duration;

/**
 * E-mail com o link para criar uma nova senha.
 */
@Service
@RequiredArgsConstructor
public class PasswordResetEmail implements PasswordResetMailer {

    private final EmailService emailService;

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
        String brand = HtmlUtils.htmlEscape(brandName, "UTF-8");
        String url = HtmlUtils.htmlEscape(link, "UTF-8");
        return """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <body style="margin:0;padding:24px;background:#f5f7fa;font-family:Arial,sans-serif;color:#14233f">
                  <div style="max-width:480px;margin:0 auto;padding:32px;background:#ffffff;border-radius:8px">
                    <h1 style="margin:0 0 24px;font-size:22px;color:#0b1730">%s</h1>
                    <p style="font-size:16px;line-height:1.5">Recebemos um pedido para criar uma nova senha para a conta <strong>%s</strong>.</p>
                    <p style="margin:28px 0">
                      <a href="%s" style="display:inline-block;padding:12px 24px;background:#1f5fc4;color:#ffffff;border-radius:6px;font-size:16px;text-decoration:none">Criar nova senha</a>
                    </p>
                    <p style="font-size:14px;line-height:1.5;color:#595959">O link vale por %d minutos e só funciona uma vez. Se o botão não abrir, copie este endereço no navegador:<br><span style="word-break:break-all">%s</span></p>
                    <p style="font-size:14px;line-height:1.5;color:#595959">Se não foi você, ignore este e-mail. Sua senha continua a mesma.</p>
                  </div>
                </body>
                </html>
                """.formatted(brand, HtmlUtils.htmlEscape(email, "UTF-8"), url, validity.toMinutes(), url);
    }
}
