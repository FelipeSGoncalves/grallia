package ifpr.edu.br.mooc.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CourseReviewReqDto(
        @NotBlank(message = "{courseReview.status.notblank}")
        @Pattern(regexp = "aprovado|reprovado", message = "{courseReview.status.pattern}")
        String status,

        @Size(max = 500, message = "{courseReview.reason.size}")
        String motivo
) {}
