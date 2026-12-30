package ifpr.edu.br.mooc.usuarios;

import java.util.List;

public enum UserRole {
    STUDENT,
    TEACHER,
    ADMIN;

    /**
     * O professor continua sendo aluno: ele se inscreve em cursos e recebe certificados.
     */
    public List<UserRole> grantedRoles() {
        return this == TEACHER ? List.of(TEACHER, STUDENT) : List.of(this);
    }
}
