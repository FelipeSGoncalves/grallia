package ifpr.edu.br.mooc.usuarios.controller.impl;

import ifpr.edu.br.mooc.usuarios.CurrentUserService;
import ifpr.edu.br.mooc.usuarios.controller.AccountController;
import ifpr.edu.br.mooc.usuarios.dto.CorrectNameRequest;
import ifpr.edu.br.mooc.usuarios.dto.DeleteAccountRequest;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import ifpr.edu.br.mooc.usuarios.security.AuthCookieService;
import ifpr.edu.br.mooc.usuarios.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class AccountControllerImpl implements AccountController {

    private final AccountService accountService;
    private final CurrentUserService currentUserService;
    private final AuthCookieService authCookieService;

    @Override
    @GetMapping("/me/data")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> export() {
        return ResponseEntity.ok(accountService.export(currentUserService.getCurrentUserId()));
    }

    /**
     * É POST porque leva a senha no corpo, que alguns proxies descartam no DELETE.
     */
    @Override
    @PostMapping("/me/deletion")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> delete(
            @Valid @RequestBody DeleteAccountRequest request,
            HttpServletRequest httpRequest
    ) {
        accountService.delete(currentUserService.getCurrentUserId(), request.password(), httpRequest.getRemoteAddr());
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, authCookieService.clear().toString())
                .build();
    }

    @Override
    @PatchMapping("/{userId}/name")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> correctName(
            @PathVariable Long userId,
            @Valid @RequestBody CorrectNameRequest request
    ) {
        return ResponseEntity.ok(accountService.correctName(userId, request.fullName()));
    }
}
