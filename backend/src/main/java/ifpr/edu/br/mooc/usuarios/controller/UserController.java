package ifpr.edu.br.mooc.usuarios.controller;

import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.usuarios.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

public interface UserController {

    ResponseEntity<UserResponse> createUser(CreateUserRequest request, HttpServletRequest httpRequest);

    ResponseEntity<UserResponse> updateCurrentUser(UpdateUserRequest request, HttpServletRequest httpRequest);

    ResponseEntity<UserResponse> updateUserStatus(Long userId, UpdateUserStatusRequest request);

    ResponseEntity<Long> countStudents();

    ResponseEntity<UserResponse> getCurrentUserData();

    ResponseEntity<PageResponse<UserListResponse>> getAllStudents(
            String name,
            String email,
            Boolean active,
            Integer page,
            Integer size,
            String direction
    );
}
