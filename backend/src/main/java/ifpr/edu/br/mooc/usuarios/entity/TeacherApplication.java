package ifpr.edu.br.mooc.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * O que a pessoa informa no pedido, para a administração decidir.
 */
@Embeddable
public record TeacherApplication(
        @Column(name = "formacao_nivel", nullable = false, length = 20)
        String educationLevel,

        @Column(name = "formacao_curso", nullable = false, length = 100)
        String educationCourse,

        @Column(name = "formacao_instituicao", nullable = false, length = 100)
        String institution,

        /* O nome, e não o id: o pedido continua legível se a área mudar */
        @Column(name = "area", nullable = false, length = 100)
        String area,

        @Column(name = "experiencia", nullable = false, length = 1000)
        String experience,

        @Column(name = "link_perfil")
        String profileUrl,

        @Column(name = "curso_titulo", nullable = false, length = 100)
        String courseTitle,

        @Column(name = "curso_resumo", nullable = false, length = 500)
        String courseSummary
) {}
