package ifpr.edu.br.mooc.catalogo.repository;

import ifpr.edu.br.mooc.catalogo.Course;
import ifpr.edu.br.mooc.catalogo.CourseStatus;
import lombok.ToString;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@ToString
public class CourseSpecification implements Specification<Course> {

    private final String name;
    private final Boolean visible;
    private final CourseStatus status;
    private final Long ownerId;
    private final Long knowledgeAreaId;
    private final Long campusId;
    private final Boolean enrolled;
    private final boolean isAdmin;
    private final Set<Long> enrolledCourseIds;

    /**
     * @param ownerId professor que está vendo os próprios cursos, ou nulo no catálogo
     * @param enrolledCourseIds cursos em que o usuário está inscrito, ou nulo se ele não estiver logado
     */
    public CourseSpecification(String name, Boolean visible, CourseStatus status, Long ownerId,
                               Long knowledgeAreaId, Long campusId,
                               Boolean enrolled, boolean isAdmin, Set<Long> enrolledCourseIds) {
        this.name = name;
        this.visible = visible;
        this.status = status;
        this.ownerId = ownerId;
        this.knowledgeAreaId = knowledgeAreaId;
        this.campusId = campusId;
        this.enrolled = enrolled;
        this.isAdmin = isAdmin;
        this.enrolledCourseIds = enrolledCourseIds;
    }

    @Override
    public Predicate toPredicate(Root<Course> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        List<Predicate> predicates = new ArrayList<>();

        if (name != null && !name.isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }

        if (status != null) {
            predicates.add(cb.equal(root.get("status"), status));
        }

        if (ownerId != null) {
            predicates.add(cb.equal(root.get("ownerId"), ownerId));
        }

        // Lógica de visibilidade
        if (isAdmin || ownerId != null) {
            if (visible != null) {
                predicates.add(cb.equal(root.get("visible"), visible));
            }
        } else {
            if (visible != null && visible) {
                predicates.add(cb.equal(root.get("visible"), true));
            } else if (visible != null && !visible) {
                if (enrolledCourseIds != null) {
                    predicates.add(cb.and(
                            cb.equal(root.get("visible"), false),
                            root.get("id").in(enrolledCourseIds)
                    ));
                } else {
                    predicates.add(cb.equal(root.get("visible"), true));
                    predicates.add(cb.equal(root.get("visible"), false));
                }
            } else {
                if (enrolledCourseIds != null) {
                    predicates.add(cb.or(
                            cb.equal(root.get("visible"), true),
                            root.get("id").in(enrolledCourseIds)
                    ));
                } else {
                    predicates.add(cb.equal(root.get("visible"), true));
                }
            }
        }

        // Filtro de área de conhecimento
        if (knowledgeAreaId != null) {
            predicates.add(cb.equal(root.get("knowledgeAreaId"), knowledgeAreaId));
        }

        // Filtro de campus
        if (campusId != null) {
            predicates.add(cb.equal(root.get("campusId"), campusId));
        }

        // Filtro de matrícula (enrolled)
        if (enrolled != null && enrolledCourseIds != null) {
            if (enrolled) {
                // Cursos onde está matriculado
                predicates.add(root.get("id").in(enrolledCourseIds));
            } else {
                // Cursos onde NÃO está matriculado
                predicates.add(cb.not(root.get("id").in(enrolledCourseIds)));
            }
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}