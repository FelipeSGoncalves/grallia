package ifpr.edu.br.mooc.usuarios.repository;

import ifpr.edu.br.mooc.usuarios.entity.PendingRegistration;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

public interface PendingRegistrationRepository extends JpaRepository<PendingRegistration, String> {

    /**
     * Trava a linha para que o mesmo link não seja usado duas vezes ao mesmo tempo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PendingRegistration> findByTokenHash(String tokenHash);

    @Modifying
    @Query("DELETE FROM PendingRegistration p WHERE LOWER(p.email) = LOWER(:email)")
    void deleteAllByEmail(String email);

    @Modifying
    @Transactional
    @Query("DELETE FROM PendingRegistration p WHERE p.expiresAt < :now")
    int deleteExpired(Instant now);
}
