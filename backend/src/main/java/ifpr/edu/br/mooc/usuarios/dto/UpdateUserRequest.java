package ifpr.edu.br.mooc.usuarios.dto;

import ifpr.edu.br.mooc.usuarios.validation.Adult;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdateUserRequest(
        @NotBlank(message = "{user.fullName.notblank}")
        @Size(min = 3, max = 100, message = "{user.fullName.size}")
        String fullName,

        @NotNull(message = "{user.birthDate.notnull}")
        @Past(message = "{user.birthDate.past}")
        @Adult(message = "{user.birthDate.adult}")
        LocalDate birthDate,

        @NotBlank(message = "{user.email.notblank}")
        @Email(message = "{user.email.invalid}")
        @Size(max = 70, message = "{user.email.size}")
        String email
) {}