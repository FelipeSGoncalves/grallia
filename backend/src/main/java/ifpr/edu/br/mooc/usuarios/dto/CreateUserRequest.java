package ifpr.edu.br.mooc.usuarios.dto;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record CreateUserRequest(
        @NotBlank(message = "{user.fullName.notblank}")
        @Size(min = 3, max = 100, message = "{user.fullName.size}")
        String fullName,

        @NotBlank(message = "{user.cpf.notblank}")
        @CPF(message = "{user.cpf.invalid}")
        String cpf,

        @NotNull(message = "{user.birthDate.notnull}")
        @Past(message = "{user.birthDate.past}")
        LocalDate birthDate,

        @NotBlank(message = "{user.email.notblank}")
        @Email(message = "{user.email.invalid}")
        @Size(max = 70, message = "{user.email.size}")
        String email,

        @NotBlank(message = "{user.password.notblank}")
        @Size(max = 72, message = "{user.password.size}")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "{user.password.pattern}"
        )
        String password
) {}