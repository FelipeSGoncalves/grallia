package ifpr.edu.br.mooc.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Cadastro que espera a confirmação do e-mail.
 */
@Entity
@Table(name = "cadastro_pendente")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PendingRegistration {

    @Id
    @Column(name = "token_hash", length = 64)
    private String tokenHash;

    @Column(name = "nome_completo", nullable = false, length = 100)
    private String fullName;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate birthDate;

    @Column(name = "email", nullable = false, length = 70)
    private String email;

    @Column(name = "senha", nullable = false)
    private String password;

    @Column(name = "termos_versao", nullable = false, length = 10)
    private String termsVersion;

    @Column(name = "criado_em", nullable = false)
    private Instant createdAt;

    @Column(name = "expira_em", nullable = false)
    private Instant expiresAt;
}
