package ifpr.edu.br.mooc.notificacoes.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/**
 * Aparência comum dos e-mails: a marca, um parágrafo, um botão e as observações.
 */
@Component
class EmailLayout {

    private final String brand;

    EmailLayout(@Value("${brand.name}") String brandName) {
        this.brand = escape(brandName);
    }

    /**
     * O parágrafo e as observações são HTML: passe por {@link #escape} o que vier de fora.
     */
    String html(String paragraph, String button, String link, String validity, String ignore) {
        String url = escape(link);
        return """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <body style="margin:0;padding:24px;background:#f5f7fa;font-family:Arial,sans-serif;color:#14233f">
                  <div style="max-width:480px;margin:0 auto;padding:32px;background:#ffffff;border-radius:8px">
                    <h1 style="margin:0 0 24px;font-size:22px;color:#0b1730">%s</h1>
                    <p style="font-size:16px;line-height:1.5">%s</p>
                    <p style="margin:28px 0">
                      <a href="%s" style="display:inline-block;padding:12px 24px;background:#1f5fc4;color:#ffffff;border-radius:6px;font-size:16px;text-decoration:none">%s</a>
                    </p>
                    <p style="font-size:14px;line-height:1.5;color:#595959">%s Se o botão não abrir, copie este endereço no navegador:<br><span style="word-break:break-all">%s</span></p>
                    <p style="font-size:14px;line-height:1.5;color:#595959">%s</p>
                  </div>
                </body>
                </html>
                """.formatted(brand, paragraph, url, button, validity, url, ignore);
    }

    static String escape(String text) {
        return HtmlUtils.htmlEscape(text, "UTF-8");
    }
}
