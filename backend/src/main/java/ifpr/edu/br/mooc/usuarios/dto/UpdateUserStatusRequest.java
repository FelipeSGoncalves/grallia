package ifpr.edu.br.mooc.usuarios.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "{user.active.notnull}")
        Boolean active
) {}