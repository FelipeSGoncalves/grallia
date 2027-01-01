package ifpr.edu.br.mooc.usuarios.service;

import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.usuarios.RegistrationMailer;
import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserRole;
import ifpr.edu.br.mooc.usuarios.dto.CreateUserRequest;
import ifpr.edu.br.mooc.usuarios.dto.LoginResponse;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import ifpr.edu.br.mooc.usuarios.entity.PendingRegistration;
import ifpr.edu.br.mooc.usuarios.repository.PendingRegistrationRepository;
import ifpr.edu.br.mooc.usuarios.repository.UserRepository;
import ifpr.edu.br.mooc.usuarios.security.PasswordConfirmation;
import ifpr.edu.br.mooc.usuarios.security.RegistrationAttemptService;
import ifpr.edu.br.mooc.usuarios.security.SecretToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Cadastro com confirmação do e-mail. Sem um e-mail configurado, a conta é criada na hora.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private static final Duration VALIDITY = Duration.ofHours(24);

    private final UserService userService;
    private final AuthService authService;
    private final UserRepository userRepository;
    private final PendingRegistrationRepository pendingRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordConfirmation passwordConfirmation;
    private final RegistrationAttemptService attemptService;
    private final RegistrationMailer mailer;
    private final TaskExecutor applicationTaskExecutor;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    /**
     * Devolve a conta criada, ou vazio se falta confirmar o e-mail. Nesse caso, a consulta ao banco e o envio acontecem
     * depois da resposta, para nem ela nem o tempo dela revelarem se o e-mail já tem conta.
     */
    public Optional<UserResponse> register(CreateUserRequest request, String clientIp) {
        attemptService.registerAttempt(clientIp);
        if (!mailer.isEnabled()) {
            return Optional.of(userService.createUser(request));
        }
        attemptService.registerEmail(request.email());

        Instant now = Instant.now();
        applicationTaskExecutor.execute(() -> sendEmail(request, now));
        return Optional.empty();
    }

    /**
     * Pede a senha do cadastro. Sem isso, quem usasse o e-mail de outra pessoa teria uma conta com a senha que escolheu
     * assim que ela clicasse no link.
     */
    @Transactional
    public LoginResponse confirm(String token, String password, String clientIp) {
        PendingRegistration pending = pendingRepository.findByTokenHash(SecretToken.hash(token))
                .filter(found -> found.getExpiresAt().isAfter(Instant.now()))
                .filter(found -> !userRepository.existsByEmailIgnoreCase(found.getEmail()))
                .orElseThrow(() -> new BadRequestException(
                        "Este link não vale mais. Se você já confirmou o cadastro, entre. Senão, cadastre-se de novo."));
        User user = User.builder()
                .fullName(pending.getFullName())
                .birthDate(pending.getBirthDate())
                .email(pending.getEmail())
                .password(pending.getPassword())
                .userRole(UserRole.STUDENT)
                .build();
        user.acceptTerms(pending.getTermsVersion(), pending.getCreatedAt());
        passwordConfirmation.require(user, password, clientIp);

        pendingRepository.deleteAllByEmail(pending.getEmail());
        User saved = userRepository.saveAndFlush(user);
        log.info("Registration confirmed for user id: {}", saved.getId());
        return authService.openSession(saved);
    }

    @Scheduled(fixedDelay = 60 * 60_000)
    void removeExpired() {
        int removed = pendingRepository.deleteExpired(Instant.now());
        if (removed > 0) {
            log.info("Expired registrations removed: {}", removed);
        }
    }

    private void sendEmail(CreateUserRequest request, Instant now) {
        try {
            if (userRepository.existsByEmailIgnoreCase(request.email())) {
                mailer.sendAlreadyRegistered(request.email(), frontendBaseUrl + "/auth/recuperar-senha");
                return;
            }
            String token = SecretToken.generate();
            pendingRepository.save(PendingRegistration.builder()
                    .tokenHash(SecretToken.hash(token))
                    .fullName(request.fullName())
                    .birthDate(request.birthDate())
                    .email(request.email())
                    .password(passwordEncoder.encode(request.password()))
                    .termsVersion(request.acceptedTermsVersion())
                    .createdAt(now)
                    .expiresAt(now.plus(VALIDITY))
                    .build());
            // Depois do "#", o código não vai para o servidor do site nem para os logs dele
            mailer.sendConfirmation(request.email(), frontendBaseUrl + "/auth/confirmar-cadastro#" + token, VALIDITY);
            log.info("Registration confirmation link sent");
        } catch (RuntimeException e) {
            log.error("Failed to send the registration e-mail: {}", e.getClass().getSimpleName());
        }
    }
}
