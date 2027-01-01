package ifpr.edu.br.mooc.usuarios;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.GreenMailUtil;
import com.icegreen.greenmail.util.ServerSetup;
import ifpr.edu.br.mooc.IntegrationTest;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Base dos testes com o envio de e-mails ligado, em um servidor SMTP de verdade, em memória. Ele é compartilhado entre
 * as classes, como o banco.
 */
abstract class MailIntegrationTest extends IntegrationTest {

    protected static final GreenMail SMTP = new GreenMail(new ServerSetup(0, null, ServerSetup.PROTOCOL_SMTP));

    static {
        SMTP.setUser("plataforma@teste.com", "plataforma@teste.com", "senha-de-app");
        SMTP.start();
    }

    @DynamicPropertySource
    static void mail(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> SMTP.getSmtp().getPort());
        registry.add("spring.mail.username", () -> "plataforma@teste.com");
        registry.add("spring.mail.password", () -> "senha-de-app");
        // O STARTTLS continua obrigatório, mas o certificado do servidor de teste é autoassinado
        registry.add("spring.mail.properties.mail.smtp.ssl.trust", () -> "*");
        registry.add("spring.mail.properties.mail.smtp.ssl.checkserveridentity", () -> "false");
    }

    @BeforeEach
    void clearInbox() throws Exception {
        SMTP.purgeEmailFromAllMailboxes();
    }

    protected MimeMessage receivedMail() {
        assertTrue(SMTP.waitForIncomingEmail(10_000, 1), "o e-mail deve chegar");
        return SMTP.getReceivedMessages()[0];
    }

    protected String bodyOf(MimeMessage message) {
        return GreenMailUtil.getWholeMessage(message).replace("=\r\n", "").replace("=3D", "=");
    }
}
