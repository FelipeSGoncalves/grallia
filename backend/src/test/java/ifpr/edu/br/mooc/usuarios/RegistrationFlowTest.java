package ifpr.edu.br.mooc.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cadastro com o envio de e-mails ligado: a conta só existe depois da confirmação.
 */
class RegistrationFlowTest extends MailIntegrationTest {

    private static final Pattern LINK = Pattern.compile("http://localhost:3000/auth/confirmar-cadastro#([\\w-]{43})");

    @Test
    void contaSoExisteDepoisDeConfirmarOEmailComASenha() throws Exception {
        String email = "confirmacao@teste.com";
        String token = registerAndReadToken(email, PASSWORD);

        assertFalse(userRepository.existsByEmailIgnoreCase(email));
        login(email, PASSWORD).andExpect(status().isUnauthorized());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM cadastro_pendente WHERE token_hash = ?",
                Integer.class, token));

        confirm(token, "Errada123").andExpect(status().isBadRequest());
        confirm(token, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("jwt_token", true))
                .andExpect(jsonPath("$.user.role").value("STUDENT"));

        User user = userRepository.findByEmail(email).orElseThrow();
        assertEquals("Aluna Nova", user.getFullName());
        assertEquals(LegalDocuments.VERSION, user.getTermsVersion());
        assertNotNull(user.getTermsAcceptedAt());
        login(email, PASSWORD).andExpect(status().isOk());
        confirm(token, PASSWORD).andExpect(status().isBadRequest());
    }

    @Test
    void emailComContaRespondeIgualERecebeUmAviso() throws Exception {
        User existing = createUser(UserRole.STUDENT);

        register(existing.getEmail(), "OutraSenha123")
                .andExpect(status().isAccepted())
                .andExpect(content().string(""));

        assertEquals("Você já tem uma conta na Grallia", receivedMail().getSubject());
        login(existing.getEmail(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void cadastroDeOutraPessoaComOMesmoEmailNaoCancelaOLink() throws Exception {
        String email = "disputa@teste.com";
        String mine = registerAndReadToken(email, PASSWORD);
        SMTP.purgeEmailFromAllMailboxes();
        String other = registerAndReadToken(email, "SenhaDoOutro1");

        confirm(other, PASSWORD).andExpect(status().isBadRequest());
        confirm(mine, PASSWORD).andExpect(status().isOk());
        confirm(other, "SenhaDoOutro1").andExpect(status().isBadRequest());
    }

    @Test
    void linkVencidoNaoCriaAConta() throws Exception {
        String email = "vencido@teste.com";
        String token = registerAndReadToken(email, PASSWORD);
        jdbc.update("UPDATE cadastro_pendente SET expira_em = now() - interval '1 second' WHERE email = ?", email);

        confirm(token, PASSWORD).andExpect(status().isBadRequest());
        assertFalse(userRepository.existsByEmailIgnoreCase(email));
    }

    @Test
    void limitaCadastrosComOMesmoEmail() throws Exception {
        for (int i = 0; i < 3; i++) {
            register("insistente@teste.com", PASSWORD).andExpect(status().isAccepted());
        }
        register("insistente@teste.com", PASSWORD).andExpect(status().isTooManyRequests());
        // O envio é depois da resposta. Sem esperar, estes e-mails chegariam no meio do próximo teste
        assertTrue(SMTP.waitForIncomingEmail(10_000, 3));
    }

    private String registerAndReadToken(String email, String password) throws Exception {
        register(email, password).andExpect(status().isAccepted());
        String body = bodyOf(receivedMail());
        Matcher matcher = LINK.matcher(body);
        assertTrue(matcher.find(), "o e-mail deve trazer o link: " + body);
        return matcher.group(1);
    }

    private ResultActions register(String email, String password) throws Exception {
        return call(HttpMethod.POST, "/users/register", null, Map.of("fullName", "Aluna Nova", "birthDate", "2000-01-01",
                "email", email, "password", password, "acceptedTermsVersion", LegalDocuments.VERSION));
    }

    private ResultActions confirm(String token, String password) throws Exception {
        return call(HttpMethod.POST, "/auth/registration/confirm", null, Map.of("token", token, "password", password));
    }

    private ResultActions login(String email, String password) throws Exception {
        return call(HttpMethod.POST, "/auth/login", null, Map.of("email", email, "password", password));
    }
}
