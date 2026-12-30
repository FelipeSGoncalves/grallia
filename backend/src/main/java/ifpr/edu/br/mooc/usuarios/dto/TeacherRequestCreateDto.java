package ifpr.edu.br.mooc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TeacherRequestCreateDto(
        @NotBlank(message = "{teacherRequest.educationLevel.notblank}")
        @Pattern(regexp = "medio|tecnico|graduacao|especializacao|mestrado|doutorado",
                message = "{teacherRequest.educationLevel.pattern}")
        String educationLevel,

        @NotBlank(message = "{teacherRequest.educationCourse.notblank}")
        @Size(max = 100, message = "{teacherRequest.text.size}")
        String educationCourse,

        @NotBlank(message = "{teacherRequest.institution.notblank}")
        @Size(max = 100, message = "{teacherRequest.text.size}")
        String institution,

        @NotNull(message = "{teacherRequest.areaId.notnull}")
        Long areaId,

        @NotBlank(message = "{teacherRequest.experience.notblank}")
        @Size(max = 1000, message = "{teacherRequest.text.size}")
        String experience,

        // Só http e https: a administração abre este endereço
        @Size(max = 255, message = "{teacherRequest.text.size}")
        @Pattern(regexp = "https?://\\S+", message = "{teacherRequest.profileUrl.pattern}")
        String profileUrl,

        @NotBlank(message = "{teacherRequest.courseTitle.notblank}")
        @Size(max = 100, message = "{teacherRequest.text.size}")
        String courseTitle,

        @NotBlank(message = "{teacherRequest.courseSummary.notblank}")
        @Size(max = 500, message = "{teacherRequest.text.size}")
        String courseSummary
) {}
