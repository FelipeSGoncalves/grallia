package ifpr.edu.br.mooc.aprendizagem.service;

import ifpr.edu.br.mooc.aprendizagem.Enrollment;
import ifpr.edu.br.mooc.aprendizagem.repository.EnrollmentRepository;
import ifpr.edu.br.mooc.aprendizagem.repository.LessonProgressRepository;
import ifpr.edu.br.mooc.usuarios.PersonalDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
class StudyData implements PersonalDataSource {

    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;

    @Override
    public String section() {
        return "cursosQueEstuda";
    }

    @Override
    public List<StudiedCourse> collect(Long userId) {
        return enrollmentRepository.findByUserId(userId).stream().map(this::toStudiedCourse).toList();
    }

    private StudiedCourse toStudiedCourse(Enrollment enrollment) {
        List<WatchedLesson> lessons = lessonProgressRepository.findByEnrollmentId(enrollment.getId()).stream()
                .map(progress -> new WatchedLesson(progress.getLesson().getTitle(), progress.getWatchedSeconds(),
                        progress.getCompleted(), progress.getLastReportAt()))
                .toList();
        return new StudiedCourse(enrollment.getCourse().getName(), enrollment.getCreatedAt(),
                enrollment.getCompleted(), enrollment.getCompletedAt(), lessons);
    }

    public record StudiedCourse(String curso, LocalDateTime inscritoEm, Boolean concluido, LocalDateTime concluidoEm,
                                List<WatchedLesson> aulas) {}

    public record WatchedLesson(String aula, Integer segundosAssistidos, Boolean concluida,
                                LocalDateTime ultimoRegistroEm) {}
}
