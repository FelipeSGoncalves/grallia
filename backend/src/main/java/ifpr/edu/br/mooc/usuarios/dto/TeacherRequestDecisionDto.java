package ifpr.edu.br.mooc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TeacherRequestDecisionDto(
        @NotBlank(message = "{teacherRequest.status.notblank}")
        @Pattern(regexp = "aprovado|reprovado", message = "{teacherRequest.status.pattern}")
        String status,

        @Size(max = 500, message = "{teacherRequest.reason.size}")
        String rejectionReason
) {}
