package ifpr.edu.br.mooc.usuarios.dto;

import ifpr.edu.br.mooc.usuarios.LegalDocuments;
import ifpr.edu.br.mooc.usuarios.validation.Adult;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateUserRequest(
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
        String email,

        @NotBlank(message = "{user.password.notblank}")
        @Size(max = 72, message = "{user.password.size}")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "{user.password.pattern}"
        )
        String password,

        // A versão que a pessoa viu na tela. Se os termos mudaram no meio do cadastro, ela precisa ler os novos
        @NotNull(message = "{user.terms.accept}")
        @Pattern(regexp = LegalDocuments.VERSION, message = "{user.terms.accept}")
        String acceptedTermsVersion
) {}