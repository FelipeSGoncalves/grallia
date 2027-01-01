package ifpr.edu.br.mooc.usuarios.controller.impl;

import ifpr.edu.br.mooc.usuarios.controller.AuthController;
import ifpr.edu.br.mooc.usuarios.dto.ConfirmRegistrationRequest;
import ifpr.edu.br.mooc.usuarios.dto.LoginRequest;
import ifpr.edu.br.mooc.usuarios.dto.LoginResponse;
import ifpr.edu.br.mooc.usuarios.dto.PasswordResetConfirmRequest;
import ifpr.edu.br.mooc.usuarios.dto.PasswordResetRequest;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import ifpr.edu.br.mooc.usuarios.security.AuthCookieService;
import ifpr.edu.br.mooc.usuarios.security.JwtUserPrincipal;
import ifpr.edu.br.mooc.usuarios.service.AuthService;
import ifpr.edu.br.mooc.usuarios.service.PasswordResetService;
import ifpr.edu.br.mooc.usuarios.service.RegistrationService;
import ifpr.edu.br.mooc.usuarios.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthControllerImpl implements AuthController {

    private final AuthService authService;
    private final AuthCookieService authCookieService;
    private final UserService userService;
    private final PasswordResetService passwordResetService;
    private final RegistrationService registrationService;

    @Override
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        return withSession(authService.authenticate(request, httpRequest.getRemoteAddr()));
    }

    @Override
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return noSession();
    }

    /**
     * Responde igual com ou sem conta para o e-mail informado.
     */
    @Override
    @PostMapping("/password-reset")
    public ResponseEntity<Void> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request,
            HttpServletRequest httpRequest
    ) {
        passwordResetService.request(request.email(), httpRequest.getRemoteAddr());
        return ResponseEntity.accepted().build();
    }

    @Override
    @PostMapping("/password-reset/confirm")
    public ResponseEntity<Void> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmRequest request) {
        passwordResetService.confirm(request.token(), request.password());
        return noSession();
    }

    @Override
    @PostMapping("/registration/confirm")
    public ResponseEntity<LoginResponse> confirmRegistration(
            @Valid @RequestBody ConfirmRegistrationRequest request,
            HttpServletRequest httpRequest
    ) {
        return withSession(registrationService.confirm(request.token(), request.password(), httpRequest.getRemoteAddr()));
    }

    /**
     * Devolve o usuário da sessão atual. Sem sessão válida, responde 204 e apaga o cookie que tiver sobrado.
     */
    @Override
    @GetMapping("/session")
    public ResponseEntity<UserResponse> session(HttpServletRequest httpRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof JwtUserPrincipal principal) {
            return ResponseEntity.ok(userService.getCurrentUserData(principal.getId()));
        }
        return authCookieService.read(httpRequest).isPresent()
                ? noSession()
                : ResponseEntity.noContent().build();
    }

    private ResponseEntity<LoginResponse> withSession(LoginResponse response) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        authCookieService.create(response.access_token(), response.expires_in()).toString())
                .body(response);
    }

    private <T> ResponseEntity<T> noSession() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, authCookieService.clear().toString())
                .build();
    }
}
