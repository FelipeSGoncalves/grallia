package ifpr.edu.br.mooc.usuarios.dto;

import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserRole;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Dados da conta no arquivo que a pessoa baixa. Os nomes em português são para ela conseguir ler.
 */
public record AccountData(
        String nome,
        LocalDate dataNascimento,
        String email,
        UserRole perfil,
        LocalDateTime criadaEm,
        Instant ultimoAcessoEm,
        String versaoDosTermosAceita,
        Instant termosAceitosEm
) {
    public static AccountData of(User user) {
        return new AccountData(
                user.getFullName(),
                user.getBirthDate(),
                user.getEmail(),
                user.getUserRole(),
                user.getCreatedAt(),
                user.getLastAccessAt(),
                user.getTermsVersion(),
                user.getTermsAcceptedAt()
        );
    }
}
