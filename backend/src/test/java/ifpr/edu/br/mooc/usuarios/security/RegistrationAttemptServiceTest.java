package ifpr.edu.br.mooc.usuarios.security;

import ifpr.edu.br.mooc.exceptions.base.TooManyRequestsException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegistrationAttemptServiceTest {

    private final AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2027-01-01T00:00:00Z"));
    private final RegistrationAttemptService service = new RegistrationAttemptService(new Clock() {
        @Override
        public Instant instant() {
            return now.get();
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    });

    @Test
    void bloqueiaCadastrosEmMassaSoDoMesmoIpELiberaDepoisDaJanela() {
        for (int i = 0; i < RegistrationAttemptService.MAX_PER_IP; i++) {
            service.registerAttempt("10.0.0.1");
        }
        assertThrows(TooManyRequestsException.class, () -> service.registerAttempt("10.0.0.1"));
        assertDoesNotThrow(() -> service.registerAttempt("10.0.0.2"));

        now.updateAndGet(instant -> instant.plus(RegistrationAttemptService.WINDOW));
        assertDoesNotThrow(() -> service.registerAttempt("10.0.0.1"));
    }
}
