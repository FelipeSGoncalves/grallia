package ifpr.edu.br.mooc.usuarios.controller;

import ifpr.edu.br.mooc.usuarios.dto.ConfirmRegistrationRequest;
import ifpr.edu.br.mooc.usuarios.dto.LoginRequest;
import ifpr.edu.br.mooc.usuarios.dto.LoginResponse;
import ifpr.edu.br.mooc.usuarios.dto.PasswordResetConfirmRequest;
import ifpr.edu.br.mooc.usuarios.dto.PasswordResetRequest;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

public interface AuthController {

    ResponseEntity<LoginResponse> login(LoginRequest request, HttpServletRequest httpRequest);

    ResponseEntity<Void> logout();

    ResponseEntity<Void> requestPasswordReset(PasswordResetRequest request, HttpServletRequest httpRequest);

    ResponseEntity<Void> confirmPasswordReset(PasswordResetConfirmRequest request);

    ResponseEntity<LoginResponse> confirmRegistration(ConfirmRegistrationRequest request, HttpServletRequest httpRequest);

    ResponseEntity<UserResponse> session(HttpServletRequest httpRequest);

}
