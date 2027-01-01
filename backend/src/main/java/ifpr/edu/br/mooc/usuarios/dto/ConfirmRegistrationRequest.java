package ifpr.edu.br.mooc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmRegistrationRequest(
        @NotBlank(message = "{passwordReset.token.notblank}")
        String token,

        @NotBlank(message = "{user.password.notblank}")
        String password
) {}
