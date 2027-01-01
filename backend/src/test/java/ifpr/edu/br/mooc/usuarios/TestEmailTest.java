package ifpr.edu.br.mooc.usuarios;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Situação do e-mail e mensagem de teste no painel.
 */
class TestEmailTest extends MailIntegrationTest {

    @Test
    void administradorEnviaOTesteParaSiMesmo() throws Exception {
        User admin = createUser(UserRole.ADMIN);

        call(HttpMethod.GET, "/admin/email", admin, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.sender").value("plataforma@teste.com"));
        call(HttpMethod.POST, "/admin/email/test", admin, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sentTo").value(admin.getEmail()));

        MimeMessage message = receivedMail();
        assertEquals(admin.getEmail(), message.getAllRecipients()[0].toString());
        assertEquals("Teste de e-mail da Grallia", message.getSubject());
    }

    @Test
    void outrosPerfisNaoTemAcesso() throws Exception {
        for (UserRole role : new UserRole[]{UserRole.STUDENT, UserRole.TEACHER}) {
            User user = createUser(role);
            call(HttpMethod.GET, "/admin/email", user, null).andExpect(status().isForbidden());
            call(HttpMethod.POST, "/admin/email/test", user, null).andExpect(status().isForbidden());
        }
        call(HttpMethod.POST, "/admin/email/test", null, null).andExpect(status().isUnauthorized());
    }
}
