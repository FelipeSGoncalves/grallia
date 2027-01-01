package ifpr.edu.br.mooc.usuarios.dto;

import ifpr.edu.br.mooc.usuarios.UserRole;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserListResponse(
        Long id,
        String fullName,
        String email,
        LocalDate birthDate,
        Boolean active,
        UserRole role,
        LocalDateTime createdAt
) {
}