package ifpr.edu.br.mooc.usuarios;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Recuperação de senha com um servidor SMTP de verdade, em memória.
 */
class PasswordResetFlowTest extends MailIntegrationTest {

    private static final String NEW_PASSWORD = "NovaSenha123";
    private static final Pattern LINK = Pattern.compile("http://localhost:3000/auth/nova-senha#([\\w-]{43})");

    @Test
    void linkTrocaASenhaUmaVezEEncerraAsSessoesAbertas() throws Exception {
        User student = createUser(UserRole.STUDENT);
        var oldSession = sessionOf(student);
        // O token guarda só os segundos
        Thread.sleep(1100);

        String token = requestToken(student.getEmail());
        assertFalse(jdbc.queryForObject("SELECT token_hash FROM recuperacao_senha WHERE usuario_id = ?",
                String.class, student.getId()).contains(token));
        confirm(token, NEW_PASSWORD).andExpect(status().isNoContent());

        login(student.getEmail(), PASSWORD).andExpect(status().isUnauthorized());
        login(student.getEmail(), NEW_PASSWORD).andExpect(status().isOk());
        mockMvc.perform(get("/users/me").cookie(oldSession)).andExpect(status().isUnauthorized());
        call(HttpMethod.GET, "/users/me", student, null).andExpect(status().isOk());

        confirm(token, "OutraSenha123").andExpect(status().isBadRequest());
    }

    @Test
    void emailSaiComRemetenteEDestinatarioCertos() throws Exception {
        User student = createUser(UserRole.STUDENT);
        MimeMessage message = requestMail(student.getEmail().toUpperCase(Locale.ROOT));

        assertEquals("Grallia <plataforma@teste.com>", message.getFrom()[0].toString());
        assertEquals(student.getEmail(), message.getAllRecipients()[0].toString());
        assertEquals("Crie uma nova senha na Grallia", message.getSubject());
        String body = bodyOf(message);
        assertTrue(body.contains("para a conta " + student.getEmail() + " na Grallia"), body);
        assertTrue(body.contains("<strong>" + student.getEmail() + "</strong>"), body);
        assertTrue(body.contains("vale por 30 minutos"), body);
    }

    @Test
    void pedidoNovoCancelaOLinkAnterior() throws Exception {
        User student = createUser(UserRole.STUDENT);
        String first = requestToken(student.getEmail());
        SMTP.purgeEmailFromAllMailboxes();
        String second = requestToken(student.getEmail());

        confirm(first, NEW_PASSWORD).andExpect(status().isBadRequest());
        confirm(second, NEW_PASSWORD).andExpect(status().isNoContent());
    }

    @Test
    void recusaLinkVencidoESenhaFraca() throws Exception {
        User student = createUser(UserRole.STUDENT);
        String token = requestToken(student.getEmail());

        confirm(token, "fraca").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        confirm(token, "Aa1" + "x".repeat(70)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("A senha deve ter no máximo 72 caracteres"));

        jdbc.update("UPDATE recuperacao_senha SET expira_em = now() - interval '1 second' WHERE usuario_id = ?",
                student.getId());
        confirm(token, NEW_PASSWORD).andExpect(status().isBadRequest());
        login(student.getEmail(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void contaInexistenteOuDesativadaRespondeIgualENaoRecebeEmail() throws Exception {
        User inactive = createUser(UserRole.STUDENT);
        inactive.setActive(false);
        userRepository.save(inactive);

        request("ninguem@teste.com").andExpect(status().isAccepted());
        request(inactive.getEmail()).andExpect(status().isAccepted());

        assertFalse(SMTP.waitForIncomingEmail(1500, 1));
    }

    @Test
    void contaDesativadaDepoisDoPedidoNaoTrocaASenha() throws Exception {
        User student = createUser(UserRole.STUDENT);
        String token = requestToken(student.getEmail());
        jdbc.update("UPDATE usuario SET ativo = false WHERE id = ?", student.getId());

        confirm(token, NEW_PASSWORD).andExpect(status().isBadRequest());
    }

    @Test
    void limitaPedidosMesmoSemConta() throws Exception {
        for (int i = 0; i < 3; i++) {
            request("limite@teste.com").andExpect(status().isAccepted());
        }
        request("limite@teste.com").andExpect(status().isTooManyRequests());
    }

    @Test
    void novaSenhaLiberaContaBloqueadaPorTentativas() throws Exception {
        User student = createUser(UserRole.STUDENT);
        for (int i = 0; i < 10; i++) {
            login(student.getEmail(), "errada").andExpect(status().isUnauthorized());
        }
        login(student.getEmail(), PASSWORD).andExpect(status().isTooManyRequests());

        confirm(requestToken(student.getEmail()), NEW_PASSWORD).andExpect(status().isNoContent());
        login(student.getEmail(), NEW_PASSWORD).andExpect(status().isOk());
    }

    private String requestToken(String email) throws Exception {
        String body = bodyOf(requestMail(email));
        Matcher matcher = LINK.matcher(body);
        assertTrue(matcher.find(), "o e-mail deve trazer o link: " + body);
        return matcher.group(1);
    }

    private MimeMessage requestMail(String email) throws Exception {
        request(email).andExpect(status().isAccepted());
        return receivedMail();
    }

    private ResultActions request(String email) throws Exception {
        return call(HttpMethod.POST, "/auth/password-reset", null, Map.of("email", email));
    }

    private ResultActions confirm(String token, String password) throws Exception {
        return call(HttpMethod.POST, "/auth/password-reset/confirm", null, Map.of("token", token, "password", password));
    }

    private ResultActions login(String email, String password) throws Exception {
        return call(HttpMethod.POST, "/auth/login", null, Map.of("email", email, "password", password));
    }
}
