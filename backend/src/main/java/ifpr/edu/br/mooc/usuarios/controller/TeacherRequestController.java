package ifpr.edu.br.mooc.usuarios.controller;

import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestCreateDto;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestDecisionDto;
import ifpr.edu.br.mooc.usuarios.dto.TeacherRequestResponse;
import org.springframework.http.ResponseEntity;

public interface TeacherRequestController {

    ResponseEntity<TeacherRequestResponse> send(TeacherRequestCreateDto dto);

    ResponseEntity<TeacherRequestResponse> findMine();

    ResponseEntity<PageResponse<TeacherRequestResponse>> findByStatus(String status, Integer page, Integer size);

    ResponseEntity<Long> countPending();

    ResponseEntity<TeacherRequestResponse> decide(Long userId, TeacherRequestDecisionDto dto);
}
