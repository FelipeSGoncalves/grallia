package ifpr.edu.br.mooc.usuarios;

import ifpr.edu.br.mooc.usuarios.service.InactiveAccountService;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contas sem uso: aviso por e-mail e exclusão 30 dias depois.
 */
class InactiveAccountTest extends MailIntegrationTest {

    @Autowired
    private InactiveAccountService service;

    @Test
    void avisaUmaVezESoApagaTrintaDiasDepois() throws Exception {
        User student = inactiveFor(UserRole.STUDENT, 800);

        service.run();
        service.run();

        MimeMessage message = receivedMail();
        assertEquals(1, SMTP.getReceivedMessages().length);
        assertEquals(student.getEmail(), message.getAllRecipients()[0].toString());
        assertTrue(bodyOf(message).contains("http://localhost:3000/auth/login"));
        assertTrue(userRepository.existsById(student.getId()));

        jdbc.update("UPDATE usuario SET aviso_inatividade_em = now() - interval '31 days' WHERE id = ?", student.getId());
        service.run();
        assertFalse(userRepository.existsById(student.getId()));
    }

    @Test
    void entrarNaContaCancelaAExclusao() throws Exception {
        User student = inactiveFor(UserRole.STUDENT, 800);
        service.run();
        assertNotNull(reload(student).getInactivityNoticeAt());

        call(HttpMethod.POST, "/auth/login", null, Map.of("email", student.getEmail(), "password", PASSWORD))
                .andExpect(status().isOk());
        assertNull(reload(student).getInactivityNoticeAt());

        SMTP.purgeEmailFromAllMailboxes();
        service.run();
        assertEquals(0, SMTP.getReceivedMessages().length);
        assertTrue(userRepository.existsById(student.getId()));
    }

    @Test
    void naoAvisaAntesDoPrazoNemAdministradorNemContaSuspensa() throws Exception {
        User recent = inactiveFor(UserRole.STUDENT, 690);
        User admin = inactiveFor(UserRole.ADMIN, 800);
        User suspended = inactiveFor(UserRole.STUDENT, 800);
        jdbc.update("UPDATE usuario SET ativo = false WHERE id = ?", suspended.getId());

        service.run();

        assertEquals(0, SMTP.getReceivedMessages().length);
        for (User user : new User[]{recent, admin, suspended}) {
            assertNull(reload(user).getInactivityNoticeAt());
        }
    }

    private User inactiveFor(UserRole role, int days) {
        User user = createUser(role);
        jdbc.update("UPDATE usuario SET ultimo_acesso_em = now() - make_interval(days => ?) WHERE id = ?",
                days, user.getId());
        return user;
    }

    private User reload(User user) {
        return userRepository.findById(user.getId()).orElseThrow();
    }
}
