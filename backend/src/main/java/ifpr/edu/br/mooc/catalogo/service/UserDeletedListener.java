package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.repository.CourseRepository;
import ifpr.edu.br.mooc.usuarios.UserDeletedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class UserDeletedListener {

    private final CourseRepository courseRepository;
    private final String brandName;

    UserDeletedListener(CourseRepository courseRepository, @Value("${brand.name}") String brandName) {
        this.courseRepository = courseRepository;
        this.brandName = brandName;
    }

    /**
     * Os cursos do professor continuam, com a administração, mas sem o nome dele. Roda na transação da exclusão,
     * enquanto o curso ainda sabe quem era o responsável.
     */
    @EventListener
    void removeProfessorName(UserDeletedEvent event) {
        courseRepository.renameProfessor(event.userId(), "Equipe " + brandName);
    }
}
