package ifpr.edu.br.mooc.usuarios.service;

import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.exceptions.base.ServiceUnavailableException;
import ifpr.edu.br.mooc.usuarios.PasswordResetMailer;
import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.entity.PasswordReset;
import ifpr.edu.br.mooc.usuarios.repository.PasswordResetRepository;
import ifpr.edu.br.mooc.usuarios.repository.UserRepository;
import ifpr.edu.br.mooc.usuarios.security.LoginAttemptService;
import ifpr.edu.br.mooc.usuarios.security.PasswordResetAttemptService;
import ifpr.edu.br.mooc.usuarios.security.SecretToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private static final Duration VALIDITY = Duration.ofMinutes(30);

    private final UserRepository userRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetMailer mailer;
    private final PasswordResetAttemptService attemptService;
    private final LoginAttemptService loginAttemptService;
    private final TaskExecutor applicationTaskExecutor;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    /**
     * A busca e o envio acontecem depois da resposta. Assim, nem o conteúdo nem o tempo
     * dela revelam se o e-mail tem conta.
     */
    public void request(String email, String clientIp) {
        if (!mailer.isEnabled()) {
            throw new ServiceUnavailableException(
                    "A recuperação de senha por e-mail não está ativada. Fale com o administrador da plataforma.");
        }
        attemptService.registerAttempt(email, clientIp);

        applicationTaskExecutor.execute(() -> userRepository.findAllByEmailIgnoreCaseAndActiveTrue(email).forEach(this::sendLink));
    }

    @Transactional
    public void confirm(String token, String newPassword) {
        PasswordReset reset = passwordResetRepository.findByTokenHash(SecretToken.hash(token))
                .filter(found -> found.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(PasswordResetService::invalidLink);
        User user = userRepository.findById(reset.getUserId())
                .filter(User::getActive)
                .orElseThrow(PasswordResetService::invalidLink);

        user.changePassword(passwordEncoder.encode(newPassword));
        passwordResetRepository.delete(reset);
        // Quem errou a senha até ser bloqueado precisa conseguir entrar com a nova
        loginAttemptService.clearAccount(user.getEmail());
        log.info("Password reset for user id: {}", user.getId());
    }

    private void sendLink(User user) {
        try {
            String token = SecretToken.generate();
            passwordResetRepository.replace(user.getId(), SecretToken.hash(token), Instant.now().plus(VALIDITY));

            // Depois do "#", o código não vai para o servidor do site nem para os logs dele
            String link = frontendBaseUrl + "/auth/nova-senha#" + token;
            mailer.sendLink(user.getEmail(), link, VALIDITY);
            log.info("Password reset link sent to user id: {}", user.getId());
        } catch (RuntimeException e) {
            log.error("Failed to send password reset link to user id: {}. {}", user.getId(), e.getMessage());
        }
    }

    private static BadRequestException invalidLink() {
        return new BadRequestException("Este link não vale mais. Peça um novo e use o e-mail mais recente.");
    }
}
