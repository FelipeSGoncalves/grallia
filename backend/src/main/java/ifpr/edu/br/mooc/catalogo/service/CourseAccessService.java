package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.Course;
import ifpr.edu.br.mooc.catalogo.CourseEnrollments;
import ifpr.edu.br.mooc.catalogo.CourseStatus;
import ifpr.edu.br.mooc.catalogo.repository.CourseRepository;
import ifpr.edu.br.mooc.exceptions.base.ConflictException;
import ifpr.edu.br.mooc.exceptions.base.ForbiddenException;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import ifpr.edu.br.mooc.exceptions.base.UnauthorizedException;
import ifpr.edu.br.mooc.usuarios.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Quem pode ver e alterar cada curso. O administrador altera todos, e o professor, só os próprios.
 */
@Component
@RequiredArgsConstructor
class CourseAccessService {

    private final CurrentUserService currentUserService;
    private final CourseRepository courseRepository;
    private final CourseEnrollments courseEnrollments;

    /**
     * Busca o curso para alterar o conteúdo dele. Em análise, só o administrador altera, para aprovar o que revisou.
     */
    Course findEditable(Long courseId) {
        Course course = findManageable(courseId);
        if (course.getStatus() == CourseStatus.IN_REVIEW && !currentUserService.isCurrentUserAdmin()) {
            throw new ConflictException("O curso está em análise. Cancele o envio para fazer alterações.");
        }
        return course;
    }

    Course findManageable(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new NotFoundException("Curso não encontrado."));
        if (!canManage(course)) {
            throw new ForbiddenException("Você só pode alterar os seus cursos.");
        }
        return course;
    }

    boolean canManage(Course course) {
        return currentUserService.isCurrentUserAdmin()
                || (currentUserService.isCurrentUserTeacher() && currentUserService.isCurrentUser(course.getOwnerId()));
    }

    /**
     * Um curso invisível só existe para quem cuida dele e para quem já está inscrito.
     */
    void checkViewable(Course course) {
        if (course.getVisible() || canManage(course) || isEnrolled(course)) {
            return;
        }
        throw new NotFoundException("Curso não encontrado.");
    }

    private boolean isEnrolled(Course course) {
        try {
            return courseEnrollments.isEnrolled(currentUserService.getCurrentUserId(), course.getId());
        } catch (UnauthorizedException e) {
            return false;
        }
    }
}
