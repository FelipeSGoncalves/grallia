package ifpr.edu.br.mooc.usuarios;

import java.util.Optional;

/**
 * Consulta às contas para os outros módulos. Só o módulo de usuários altera uma conta.
 */
public interface UserLookup {

    Optional<User> findUser(Long userId);
}
