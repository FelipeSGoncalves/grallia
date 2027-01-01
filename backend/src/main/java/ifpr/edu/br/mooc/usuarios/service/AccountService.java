package ifpr.edu.br.mooc.usuarios.service;

import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import ifpr.edu.br.mooc.usuarios.PersonalDataSource;
import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserDeletedEvent;
import ifpr.edu.br.mooc.usuarios.UserRole;
import ifpr.edu.br.mooc.usuarios.dto.AccountData;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import ifpr.edu.br.mooc.usuarios.mapper.UserMapper;
import ifpr.edu.br.mooc.usuarios.repository.UserRepository;
import ifpr.edu.br.mooc.usuarios.security.PasswordConfirmation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Direitos da pessoa sobre os próprios dados (LGPD, art. 18): cópia, correção e exclusão.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final TeacherRequestService teacherRequestService;
    private final PasswordConfirmation passwordConfirmation;
    private final ApplicationEventPublisher eventPublisher;
    private final List<PersonalDataSource> personalDataSources;

    @Transactional(readOnly = true)
    public Map<String, Object> export(Long userId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("conta", AccountData.of(findUser(userId)));
        data.put("pedidoDeProfessor", teacherRequestService.findByUser(userId).orElse(null));
        personalDataSources.stream()
                .sorted(Comparator.comparing(PersonalDataSource::section))
                .forEach(source -> data.put(source.section(), source.collect(userId)));
        return data;
    }

    /**
     * Apaga a conta e tudo o que é da pessoa. Não dá para desfazer.
     */
    @Transactional
    public void delete(Long userId, String password, String clientIp) {
        User user = findUser(userId);
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new BadRequestException("A conta de um administrador não pode ser excluída.");
        }
        passwordConfirmation.require(user, password, clientIp);

        delete(user);
        log.info("Account deleted: {}", userId);
    }

    /**
     * Apaga a conta sem uso. Não faz nada se a pessoa entrou nesse meio-tempo.
     */
    @Transactional
    public void deleteInactive(Long userId, Instant accessLimit, Instant noticeLimit) {
        userRepository.lockIfStillInactive(userId, accessLimit, noticeLimit).ifPresent(user -> {
            delete(user);
            log.info("Inactive account deleted: {}", userId);
        });
    }

    /**
     * Correção pedida à administração: o aluno não muda o próprio nome, porque ele sai no certificado.
     */
    @Transactional
    public UserResponse correctName(Long userId, String fullName) {
        User user = findUser(userId);
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new BadRequestException("O nome de um administrador não pode ser alterado.");
        }
        user.setFullName(fullName);
        log.info("Name corrected by the administration for user id: {}", userId);
        return userMapper.toResponse(user);
    }

    private void delete(User user) {
        eventPublisher.publishEvent(new UserDeletedEvent(user.getId()));
        userRepository.delete(user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
    }
}
