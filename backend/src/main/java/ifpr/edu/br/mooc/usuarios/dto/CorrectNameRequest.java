package ifpr.edu.br.mooc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CorrectNameRequest(
        @NotBlank(message = "{user.fullName.notblank}")
        @Size(min = 3, max = 100, message = "{user.fullName.size}")
        String fullName
) {}
