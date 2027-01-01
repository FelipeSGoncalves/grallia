package ifpr.edu.br.mooc.usuarios.repository;

import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserRole;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByEmail(String email);

    List<User> findAllByEmailIgnoreCaseAndActiveTrue(String email);

    Optional<User> findByEmailAndActiveTrue(String email);

    boolean existsByUserRole(UserRole userRole);

    long countByUserRole(UserRole userRole);

    /**
     * Registra a entrada na conta e cancela o aviso de exclusão.
     */
    @Modifying
    @Query("UPDATE User u SET u.lastAccessAt = :now, u.inactivityNoticeAt = NULL WHERE u.id = :id")
    void registerAccess(Long id, Instant now);

    // Contas suspensas ficam de fora: a pessoa não conseguiria entrar para evitar a exclusão
    @Query("""
            SELECT u FROM User u
            WHERE u.active = TRUE AND u.userRole <> ifpr.edu.br.mooc.usuarios.UserRole.ADMIN
              AND u.lastAccessAt < :accessLimit AND u.inactivityNoticeAt IS NULL
            ORDER BY u.lastAccessAt
            """)
    List<User> findInactiveToNotify(Instant accessLimit, Limit limit);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.inactivityNoticeAt = :now WHERE u.id = :id AND u.lastAccessAt < :accessLimit")
    void registerInactivityNotice(Long id, Instant accessLimit, Instant now);

    @Query("""
            SELECT u.id FROM User u
            WHERE u.active = TRUE AND u.userRole <> ifpr.edu.br.mooc.usuarios.UserRole.ADMIN
              AND u.lastAccessAt < :accessLimit AND u.inactivityNoticeAt < :noticeLimit
            """)
    List<Long> findInactiveToDelete(Instant accessLimit, Instant noticeLimit);

    /**
     * Trava a conta: quem entrar durante a limpeza não perde os dados.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT u FROM User u
            WHERE u.id = :id AND u.active = TRUE AND u.userRole <> ifpr.edu.br.mooc.usuarios.UserRole.ADMIN
              AND u.lastAccessAt < :accessLimit AND u.inactivityNoticeAt < :noticeLimit
            """)
    Optional<User> lockIfStillInactive(Long id, Instant accessLimit, Instant noticeLimit);
}