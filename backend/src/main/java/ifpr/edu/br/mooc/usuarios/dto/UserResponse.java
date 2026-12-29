package ifpr.edu.br.mooc.usuarios.dto;

import ifpr.edu.br.mooc.usuarios.UserRole;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String cpf,
        LocalDate birthDate,
        String email,
        Boolean active,
        UserRole role,
        LocalDateTime createdAt
) {}