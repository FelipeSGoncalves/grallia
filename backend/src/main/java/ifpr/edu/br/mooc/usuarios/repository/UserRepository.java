package ifpr.edu.br.mooc.usuarios.repository;

import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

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
}