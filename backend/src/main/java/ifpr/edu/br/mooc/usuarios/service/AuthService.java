package ifpr.edu.br.mooc.usuarios.service;

import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserNotActiveException;
import ifpr.edu.br.mooc.usuarios.dto.LoginRequest;
import ifpr.edu.br.mooc.usuarios.dto.LoginResponse;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import ifpr.edu.br.mooc.usuarios.exception.InvalidCredentialsException;
import ifpr.edu.br.mooc.usuarios.mapper.UserMapper;
import ifpr.edu.br.mooc.usuarios.repository.UserRepository;
import ifpr.edu.br.mooc.usuarios.security.JwtUtils;
import ifpr.edu.br.mooc.usuarios.security.LoginAttemptService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;
    private final LoginAttemptService loginAttemptService;
    private String unknownUserHash;

    @PostConstruct
    void prepareUnknownUserHash() {
        unknownUserHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public LoginResponse authenticate(LoginRequest request, String clientIp) {
        loginAttemptService.registerAttempt(request.email(), clientIp);

        // Find user by email (only during login)
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> {
                    // Gasta o mesmo tempo de uma senha errada, para a demora não revelar quem tem conta
                    passwordEncoder.matches(request.password(), unknownUserHash);
                    log.warn("Authentication failed: unknown account");
                    return new InvalidCredentialsException();
                });

        // Verify password
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            log.warn("Authentication failed: invalid password for user id: {}", user.getId());
            throw new InvalidCredentialsException();
        }

        loginAttemptService.registerSuccess(request.email(), clientIp);

        // Check if user is active
        if (!user.getActive()) {
            log.warn("Authentication failed: inactive user id: {}", user.getId());
            throw new UserNotActiveException();
        }

        return openSession(user);
    }

    /**
     * Registra o acesso e gera o token de quem já provou ser o dono da conta.
     */
    @Transactional
    public LoginResponse openSession(User user) {
        userRepository.registerAccess(user.getId(), Instant.now());

        // Generate JWT token with user information
        String accessToken = jwtUtils.generateToken(user);
        Long expiresIn = jwtUtils.getExpirationTime();

        // Convert user to response DTO
        UserResponse userResponse = userMapper.toResponse(user);

        log.info("User authenticated successfully: {}", user.getId());

        return new LoginResponse(accessToken, expiresIn, userResponse);
    }
}