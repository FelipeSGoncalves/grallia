package ifpr.edu.br.mooc.usuarios.repository;

import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserRole;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification implements Specification<User> {

    private final String name;
    private final String email;
    private final Boolean active;

    public UserSpecification(String name, String email, Boolean active) {
        this.name = name;
        this.email = email;
        this.active = active;
    }

    @Override
    public Predicate toPredicate(Root<User> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
        List<Predicate> predicates = new ArrayList<>();

        // Alunos e professores. A administração não aparece
        predicates.add(criteriaBuilder.notEqual(root.get("userRole"), UserRole.ADMIN));

        // Filtro por nome (busca parcial, case insensitive)
        if (name != null && !name.isEmpty()) {
            predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("fullName")),
                    "%" + name.toLowerCase() + "%"
            ));
        }

        // Filtro por email (busca parcial, case insensitive)
        if (email != null && !email.isEmpty()) {
            predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("email")),
                    "%" + email.toLowerCase() + "%"
            ));
        }

        // Filtro por status ativo/inativo
        if (active != null) {
            predicates.add(criteriaBuilder.equal(root.get("active"), active));
        }

        return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    }
}