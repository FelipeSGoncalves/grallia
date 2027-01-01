package ifpr.edu.br.mooc.certificados.repository;

import ifpr.edu.br.mooc.certificados.entity.CertificateRequest;
import ifpr.edu.br.mooc.certificados.entity.CertificateRequestStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CertificateRequestRepository extends JpaRepository<CertificateRequest, String>, JpaSpecificationExecutor<CertificateRequest> {

    @Query("SELECT r FROM CertificateRequest r JOIN FETCH r.enrollment e JOIN FETCH e.course WHERE e.userId = :userId ORDER BY r.createdAt")
    List<CertificateRequest> findByUserId(@Param("userId") Long userId);

    boolean existsByEnrollmentId(Long enrollmentId);

    Optional<CertificateRequest> findByEnrollmentId(Long enrollmentId);

    long countByStatus(CertificateRequestStatus status);

    List<CertificateRequest> findByStatus(CertificateRequestStatus status);
}