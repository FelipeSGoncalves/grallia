package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.repository.CourseRepository;
import ifpr.edu.br.mooc.usuarios.PersonalDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
class TaughtCoursesData implements PersonalDataSource {

    private final CourseRepository courseRepository;

    @Override
    public String section() {
        return "cursosQueEnsina";
    }

    @Override
    public List<TaughtCourse> collect(Long userId) {
        return courseRepository.findByOwnerIdOrderByIdAsc(userId).stream()
                .map(course -> new TaughtCourse(course.getName(), course.getDescription(), course.getProfessorName(),
                        course.getCreatedAt()))
                .toList();
    }

    public record TaughtCourse(String curso, String descricao, String nomeExibido, LocalDateTime criadoEm) {}
}
