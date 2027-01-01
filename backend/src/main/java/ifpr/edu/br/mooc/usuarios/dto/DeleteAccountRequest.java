package ifpr.edu.br.mooc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record DeleteAccountRequest(
        @NotBlank(message = "{user.password.notblank}")
        String password
) {}
