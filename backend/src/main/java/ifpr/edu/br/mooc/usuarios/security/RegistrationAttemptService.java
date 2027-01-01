package ifpr.edu.br.mooc.usuarios.security;

import ifpr.edu.br.mooc.exceptions.base.TooManyRequestsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;

/**
 * Limita os cadastros por IP, para um robô não criar contas em massa nem testar
 * uma lista de e-mails.
 */
@Service
public class RegistrationAttemptService {

    // Cabe uma turma inteira se cadastrando pela internet da escola
    static final int MAX_PER_IP = 60;
    // Cada cadastro envia um e-mail, e ninguém deve encher a caixa de entrada de outra pessoa
    static final int MAX_PER_EMAIL = 3;
    static final Duration WINDOW = Duration.ofHours(1);

    private final WindowCounter attempts;

    @Autowired
    public RegistrationAttemptService() {
        this(Clock.systemUTC());
    }

    RegistrationAttemptService(Clock clock) {
        this.attempts = new WindowCounter(clock, WINDOW);
    }

    /**
     * Conta também os cadastros recusados, que revelam se o e-mail já tem conta.
     */
    public void registerAttempt(String ip) {
        if (attempts.increment("ip:" + ip) > MAX_PER_IP) {
            throw new TooManyRequestsException("Muitos cadastros a partir desta rede. Aguarde uma hora e tente novamente.");
        }
    }

    /**
     * Conta também e-mails que já têm conta, para que o limite não revele quem tem.
     */
    public void registerEmail(String email) {
        if (attempts.increment("email:" + email.toLowerCase(Locale.ROOT)) > MAX_PER_EMAIL) {
            throw new TooManyRequestsException("Muitos cadastros com este e-mail. Aguarde uma hora e tente novamente.");
        }
    }

    @Scheduled(fixedDelay = 60_000)
    void removeExpired() {
        attempts.removeExpired();
    }
}
