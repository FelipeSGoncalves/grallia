package ifpr.edu.br.mooc.usuarios.service;

import ifpr.edu.br.mooc.usuarios.InactivityMailer;
import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Apaga as contas de aluno e professor sem uso, para não guardar dados pessoais sem motivo (LGPD, art. 16).
 * Os prazos estão na política de privacidade.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InactiveAccountService {

    private static final String TIME_ZONE = "America/Sao_Paulo";
    private static final Duration MAX_INACTIVITY = Duration.ofDays(2 * 365);
    private static final Duration NOTICE = Duration.ofDays(30);
    // Os provedores limitam os envios por dia, e os links de cadastro e de nova senha usam o mesmo limite
    private static final int MAX_NOTICES_PER_DAY = 100;

    private final UserRepository userRepository;
    private final AccountService accountService;
    private final InactivityMailer mailer;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    /**
     * Sem um e-mail configurado, não há como avisar, então nenhuma conta é apagada.
     */
    @Scheduled(cron = "0 0 4 * * *", zone = TIME_ZONE)
    public void run() {
        if (!mailer.isEnabled()) {
            return;
        }
        Instant now = Instant.now();
        deleteNotified(now);
        notifyInactive(now);
    }

    private void deleteNotified(Instant now) {
        Instant accessLimit = now.minus(MAX_INACTIVITY);
        Instant noticeLimit = now.minus(NOTICE);
        for (Long userId : userRepository.findInactiveToDelete(accessLimit, noticeLimit)) {
            try {
                accountService.deleteInactive(userId, accessLimit, noticeLimit);
            } catch (RuntimeException e) {
                log.error("Failed to delete inactive account {}: {}", userId, e.getClass().getSimpleName());
            }
        }
    }

    private void notifyInactive(Instant now) {
        Instant accessLimit = now.minus(MAX_INACTIVITY).plus(NOTICE);
        LocalDate deletionDate = LocalDate.ofInstant(now.plus(NOTICE), ZoneId.of(TIME_ZONE));
        for (User user : userRepository.findInactiveToNotify(accessLimit, Limit.of(MAX_NOTICES_PER_DAY))) {
            try {
                mailer.sendNotice(user.getEmail(), deletionDate, frontendBaseUrl + "/auth/login");
                userRepository.registerInactivityNotice(user.getId(), accessLimit, now);
                log.info("Inactivity notice sent to user id: {}", user.getId());
            } catch (RuntimeException e) {
                // Sem o aviso registrado, a conta não é apagada, e o envio se repete no dia seguinte
                log.error("Failed to send the inactivity notice to user id {}: {}",
                        user.getId(), e.getClass().getSimpleName());
            }
        }
    }
}
