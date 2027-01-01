package ifpr.edu.br.mooc.usuarios.security;

import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.usuarios.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Pede a senha de novo antes de uma ação séria, para uma sessão esquecida aberta não bastar. Usa o mesmo limite de
 * tentativas do login.
 */
@Component
@RequiredArgsConstructor
public class PasswordConfirmation {

    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;

    public void require(User user, String password, String clientIp) {
        loginAttemptService.registerAttempt(user.getEmail(), clientIp);
        // Não é 401: a sessão continua válida, e o site levaria a pessoa para o login
        if (password == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException("Senha atual incorreta.");
        }
        loginAttemptService.registerSuccess(user.getEmail(), clientIp);
    }
}
