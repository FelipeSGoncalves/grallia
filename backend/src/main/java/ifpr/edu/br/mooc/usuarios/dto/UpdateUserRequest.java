package ifpr.edu.br.mooc.usuarios.dto;

import ifpr.edu.br.mooc.usuarios.validation.Adult;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * O nome fica de fora: ele sai no certificado e só é definido no cadastro.
 */
public record UpdateUserRequest(
        @NotNull(message = "{user.birthDate.notnull}")
        @Past(message = "{user.birthDate.past}")
        @Adult(message = "{user.birthDate.adult}")
        LocalDate birthDate,

        @NotBlank(message = "{user.email.notblank}")
        @Email(message = "{user.email.invalid}")
        @Size(max = 70, message = "{user.email.size}")
        String email,

        // Só é exigida para trocar o e-mail, que dá acesso à recuperação de senha
        String currentPassword
) {}