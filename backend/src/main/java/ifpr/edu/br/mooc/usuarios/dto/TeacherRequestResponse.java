package ifpr.edu.br.mooc.usuarios.dto;

import ifpr.edu.br.mooc.usuarios.entity.TeacherApplication;
import ifpr.edu.br.mooc.usuarios.entity.TeacherRequest;

import java.time.LocalDateTime;

public record TeacherRequestResponse(
        Long userId,
        String fullName,
        String email,
        TeacherApplication application,
        String status,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime decidedAt
) {
    public static TeacherRequestResponse of(TeacherRequest request, String fullName, String email) {
        return new TeacherRequestResponse(
                request.getUserId(),
                fullName,
                email,
                request.getApplication(),
                request.getStatus().getCode(),
                request.getRejectionReason(),
                request.getCreatedAt(),
                request.getDecidedAt()
        );
    }
}
