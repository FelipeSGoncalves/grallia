package ifpr.edu.br.mooc.usuarios.entity;

import ifpr.edu.br.mooc.usuarios.User;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Pedido do aluno para virar professor. Existe um por usuário, que guarda a última decisão.
 */
@Entity
@Table(name = "pedido_professor")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TeacherRequest {

    @Id
    @Column(name = "usuario_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private User user;

    @Embedded
    private TeacherApplication application;

    @Column(name = "status", nullable = false)
    private TeacherRequestStatus status;

    @Column(name = "motivo_recusa", length = 500)
    private String rejectionReason;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "decidido_em")
    private LocalDateTime decidedAt;

    public TeacherRequest(Long userId) {
        this.userId = userId;
    }

    public void send(TeacherApplication application) {
        this.application = application;
        this.status = TeacherRequestStatus.ANALYSIS;
        this.rejectionReason = null;
        this.createdAt = LocalDateTime.now();
        this.decidedAt = null;
    }

    public void decide(TeacherRequestStatus status, String rejectionReason) {
        this.status = status;
        this.rejectionReason = status == TeacherRequestStatus.REJECTED ? rejectionReason : null;
        this.decidedAt = LocalDateTime.now();
    }
}
