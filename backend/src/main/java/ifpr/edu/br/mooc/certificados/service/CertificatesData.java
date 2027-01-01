package ifpr.edu.br.mooc.certificados.service;

import ifpr.edu.br.mooc.certificados.repository.CertificateRepository;
import ifpr.edu.br.mooc.certificados.repository.CertificateRequestRepository;
import ifpr.edu.br.mooc.usuarios.PersonalDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
class CertificatesData implements PersonalDataSource {

    private final CertificateRepository certificateRepository;
    private final CertificateRequestRepository certificateRequestRepository;

    @Override
    public String section() {
        return "certificados";
    }

    @Override
    public Certificates collect(Long userId) {
        List<Requested> requests = certificateRequestRepository.findByUserId(userId).stream()
                .map(request -> new Requested(request.getEnrollment().getCourse().getName(),
                        request.getStatus().getDescription(), request.getRejectionReason(), request.getCreatedAt()))
                .toList();
        List<Issued> issued = certificateRepository.findByUserId(userId).stream()
                .map(certificate -> new Issued(certificate.getId(), certificate.getStudentName(),
                        certificate.getCourseName(), certificate.getWorkload(), certificate.getCampusName(),
                        certificate.getCompletionDate(), certificate.getCreatedAt()))
                .toList();
        return new Certificates(requests, issued);
    }

    public record Certificates(List<Requested> solicitacoes, List<Issued> emitidos) {}

    public record Requested(String curso, String situacao, String motivoDaRecusa, LocalDateTime pedidoEm) {}

    public record Issued(String codigo, String nome, String curso, String cargaHoraria, String campus,
                         LocalDateTime concluidoEm, LocalDateTime emitidoEm) {}
}
