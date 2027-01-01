package ifpr.edu.br.mooc.usuarios.service;

import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserLookup;
import ifpr.edu.br.mooc.usuarios.UserRole;
import ifpr.edu.br.mooc.usuarios.dto.*;
import ifpr.edu.br.mooc.usuarios.exception.DuplicateEmailException;
import ifpr.edu.br.mooc.usuarios.mapper.UserMapper;
import ifpr.edu.br.mooc.usuarios.repository.UserRepository;
import ifpr.edu.br.mooc.usuarios.repository.UserSpecification;
import ifpr.edu.br.mooc.usuarios.security.PasswordConfirmation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserLookup {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final PasswordConfirmation passwordConfirmation;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        validateNewUser(request);

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setUserRole(UserRole.STUDENT);
        user.acceptTerms(request.acceptedTermsVersion(), Instant.now());

        User savedUser = userRepository.save(user);
        log.info("User created successfully with id: {}", savedUser.getId());
        
        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public UserResponse updateCurrentUser(Long userId, UpdateUserRequest request, String clientIp) {
        log.info("Updating user data for user id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        validateUpdateUser(user, request, clientIp);

        userMapper.updateEntityFromDto(request, user);

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with id: {}", updatedUser.getId());

        return userMapper.toResponse(updatedUser);
    }

    @Transactional
    public UserResponse updateUserStatus(Long userId, UpdateUserStatusRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        if (user.getUserRole() == UserRole.ADMIN) {
            throw new BadRequestException("A conta de um administrador não pode ter o status alterado");
        }

        user.setActive(request.active());

        User updatedUser = userRepository.save(user);
        log.info("User status updated successfully. User id: {}, new status: {}", updatedUser.getId(), updatedUser.getActive());
        return userMapper.toResponse(updatedUser);
    }

    @Override
    public Optional<User> findUser(Long userId) {
        return userRepository.findById(userId);
    }

    @Transactional(readOnly = true)
    public long countStudents() {
        return userRepository.countByUserRole(UserRole.STUDENT);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserData(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserListResponse> getAllStudents(
            UserSpecification spec,
            Pageable pageable
    ) {
        log.info("Fetching students with filters");

        Page<User> usersPage = userRepository.findAll(spec, pageable);

        return new PageResponse<>(usersPage.map(userMapper::toListResponse));
    }

    private void validateNewUser(CreateUserRequest request) {
        // Check if email already exists (RF02)
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException();
        }
    }

    private void validateUpdateUser(User user, UpdateUserRequest request, String clientIp) {
        if (!user.getEmail().equals(request.email())) {
            passwordConfirmation.require(user, request.currentPassword(), clientIp);
            userRepository.findByEmail(request.email())
                    .ifPresent(existingUser -> { throw new DuplicateEmailException();});
        }
    }
}