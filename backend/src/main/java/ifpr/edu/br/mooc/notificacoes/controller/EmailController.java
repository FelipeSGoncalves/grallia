package ifpr.edu.br.mooc.notificacoes.controller;

import ifpr.edu.br.mooc.notificacoes.dto.EmailStatusResponse;
import ifpr.edu.br.mooc.notificacoes.dto.TestEmailResponse;
import org.springframework.http.ResponseEntity;

public interface EmailController {

    ResponseEntity<EmailStatusResponse> getStatus();

    ResponseEntity<TestEmailResponse> sendTest();
}
