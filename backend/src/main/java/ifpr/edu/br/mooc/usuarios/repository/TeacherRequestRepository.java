package ifpr.edu.br.mooc.usuarios.repository;

import ifpr.edu.br.mooc.usuarios.entity.TeacherRequest;
import ifpr.edu.br.mooc.usuarios.entity.TeacherRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRequestRepository extends JpaRepository<TeacherRequest, Long> {

    @EntityGraph(attributePaths = "user")
    Page<TeacherRequest> findByStatus(TeacherRequestStatus status, Pageable pageable);

    long countByStatus(TeacherRequestStatus status);
}
