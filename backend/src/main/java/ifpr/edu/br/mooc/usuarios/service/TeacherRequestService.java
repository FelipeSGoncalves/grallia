package ifpr.edu.br.mooc.usuarios.service;

import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.exceptions.base.ConflictException;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import ifpr.edu.br.mooc.usuarios.TeachingAreas;
import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserRole;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestCreateDto;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestDecisionDto;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestResponse;
import ifpr.edu.br.mooc.usuarios.entity.TeacherApplication;
import ifpr.edu.br.mooc.usuarios.entity.TeacherRequest;
import ifpr.edu.br.mooc.usuarios.entity.TeacherRequestStatus;
import ifpr.edu.br.mooc.usuarios.repository.TeacherRequestRepository;
import ifpr.edu.br.mooc.usuarios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherRequestService {

    private final TeacherRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final TeachingAreas teachingAreas;

    @Transactional
    public TeacherRequestResponse send(Long userId, TeacherRequestCreateDto dto) {
        User user = findUser(userId);
        if (user.getUserRole() != UserRole.STUDENT) {
            throw new BadRequestException("Só alunos podem pedir o perfil de professor.");
        }

        TeacherRequest request = requestRepository.findById(userId).orElseGet(() -> new TeacherRequest(userId));
        if (request.getStatus() == TeacherRequestStatus.ANALYSIS) {
            throw new ConflictException("Seu pedido já está em análise.");
        }

        String area = teachingAreas.findName(dto.areaId())
                .orElseThrow(() -> new NotFoundException("Área de conhecimento não encontrada."));
        request.send(new TeacherApplication(
                dto.educationLevel(),
                dto.educationCourse().trim(),
                dto.institution().trim(),
                area,
                dto.experience().trim(),
                dto.profileUrl(),
                dto.courseTitle().trim(),
                dto.courseSummary().trim()
        ));
        return toResponse(requestRepository.save(request), user);
    }

    @Transactional(readOnly = true)
    public Optional<TeacherRequestResponse> findByUser(Long userId) {
        return requestRepository.findById(userId).map(request -> toResponse(request, request.getUser()));
    }

    @Transactional(readOnly = true)
    public PageResponse<TeacherRequestResponse> findByStatus(TeacherRequestStatus status, Pageable pageable) {
        return new PageResponse<>(requestRepository.findByStatus(status, pageable)
                .map(request -> toResponse(request, request.getUser())));
    }

    @Transactional(readOnly = true)
    public long countPending() {
        return requestRepository.countByStatus(TeacherRequestStatus.ANALYSIS);
    }

    /**
     * Aprova ou recusa o pedido. Recusar um pedido já aprovado retira o perfil de professor.
     */
    @Transactional
    public TeacherRequestResponse decide(Long userId, TeacherRequestDecisionDto dto) {
        TeacherRequest request = requestRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado."));
        User user = findUser(userId);
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new BadRequestException("O perfil de um administrador não pode ser alterado.");
        }

        TeacherRequestStatus status = TeacherRequestStatus.fromCode(dto.status());
        request.decide(status, dto.rejectionReason());
        user.setUserRole(status == TeacherRequestStatus.APPROVED ? UserRole.TEACHER : UserRole.STUDENT);
        log.info("Teacher request of user {} decided: {}", userId, status);
        return toResponse(request, user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
    }

    private static TeacherRequestResponse toResponse(TeacherRequest request, User user) {
        return TeacherRequestResponse.of(request, user.getFullName(), user.getEmail());
    }
}
