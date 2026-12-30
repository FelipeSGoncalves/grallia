package ifpr.edu.br.mooc.usuarios.controller.impl;

import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.usuarios.CurrentUserService;
import ifpr.edu.br.mooc.usuarios.controller.TeacherRequestController;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestCreateDto;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestDecisionDto;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestResponse;
import ifpr.edu.br.mooc.usuarios.entity.TeacherRequestStatus;
import ifpr.edu.br.mooc.usuarios.service.TeacherRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/teacher-requests")
@RequiredArgsConstructor
public class TeacherRequestControllerImpl implements TeacherRequestController {

    private final TeacherRequestService teacherRequestService;
    private final CurrentUserService currentUserService;

    @Override
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<TeacherRequestResponse> send(@RequestBody @Valid TeacherRequestCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(teacherRequestService.send(currentUserService.getCurrentUserId(), dto));
    }

    /**
     * Responde 204 para quem nunca pediu.
     */
    @Override
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<TeacherRequestResponse> findMine() {
        return teacherRequestService.findByUser(currentUserService.getCurrentUserId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Override
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<TeacherRequestResponse>> findByStatus(
            @RequestParam(value = "status", defaultValue = "analise") String status,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "50") Integer size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt", "userId"));
        return ResponseEntity.ok(teacherRequestService.findByStatus(parseStatus(status), pageable));
    }

    @Override
    @GetMapping("/count/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> countPending() {
        return ResponseEntity.ok(teacherRequestService.countPending());
    }

    @Override
    @PatchMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeacherRequestResponse> decide(
            @PathVariable Long userId,
            @RequestBody @Valid TeacherRequestDecisionDto dto
    ) {
        return ResponseEntity.ok(teacherRequestService.decide(userId, dto));
    }

    private static TeacherRequestStatus parseStatus(String status) {
        try {
            return TeacherRequestStatus.fromCode(status);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Status inválido: use analise, aprovado ou reprovado.");
        }
    }
}
