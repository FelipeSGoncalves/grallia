package ifpr.edu.br.mooc.notificacoes.controller.impl;

import ifpr.edu.br.mooc.notificacoes.controller.EmailController;
import ifpr.edu.br.mooc.notificacoes.dto.EmailStatusResponse;
import ifpr.edu.br.mooc.notificacoes.dto.TestEmailResponse;
import ifpr.edu.br.mooc.notificacoes.service.TestEmail;
import ifpr.edu.br.mooc.usuarios.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Só mostra e testa o envio. A configuração fica no .env, para que quem invadir a conta de um administrador não desvie
 * os links de nova senha.
 */
@RestController
@RequestMapping("/admin/email")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class EmailControllerImpl implements EmailController {

    private final TestEmail testEmail;
    private final CurrentUserService currentUserService;

    @Override
    @GetMapping
    public ResponseEntity<EmailStatusResponse> getStatus() {
        return ResponseEntity.ok(testEmail.status());
    }

    @Override
    @PostMapping("/test")
    public ResponseEntity<TestEmailResponse> sendTest() {
        // Sempre para o próprio administrador, para o botão não servir de envio a outras pessoas
        String email = currentUserService.getCurrentUserEmail();
        testEmail.send(email);
        return ResponseEntity.ok(new TestEmailResponse(email));
    }
}
