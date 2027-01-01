package ifpr.edu.br.mooc.usuarios;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = "password")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_completo", nullable = false)
    private String fullName;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate birthDate;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "senha", nullable = false)
    private String password;

    @Column(name = "senha_alterada_em")
    private Instant passwordChangedAt;

    @Column(name = "ativo", nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "tipo_usuario", nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole userRole;

    @Column(name = "termos_versao", length = 10)
    private String termsVersion;

    @Column(name = "termos_aceitos_em")
    private Instant termsAcceptedAt;

    @Column(name = "ultimo_acesso_em", nullable = false)
    @Builder.Default
    private Instant lastAccessAt = Instant.now();

    /**
     * Quando a pessoa foi avisada de que a conta será apagada por falta de uso.
     */
    @Column(name = "aviso_inatividade_em")
    private Instant inactivityNoticeAt;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "atualizado_em", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * Troca a senha e encerra as sessões abertas até agora.
     */
    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
        this.passwordChangedAt = Instant.now();
    }

    public void acceptTerms(String version, Instant acceptedAt) {
        this.termsVersion = version;
        this.termsAcceptedAt = acceptedAt;
    }

    /**
     * O token guarda a hora em segundos, então a comparação também ignora as frações.
     */
    public boolean acceptsSessionFrom(Instant issuedAt) {
        return passwordChangedAt == null || !issuedAt.isBefore(passwordChangedAt.truncatedTo(ChronoUnit.SECONDS));
    }
}