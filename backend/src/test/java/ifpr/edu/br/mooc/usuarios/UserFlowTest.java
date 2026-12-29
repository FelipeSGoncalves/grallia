package ifpr.edu.br.mooc.usuarios;

import ifpr.edu.br.mooc.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserFlowTest extends IntegrationTest {

    @Test
    void alunoAtualizaOsPropriosDados() throws Exception {
        User student = createUser(UserRole.STUDENT);
        User other = createUser(UserRole.STUDENT);
        String email = "novo-" + student.getEmail();

        call(HttpMethod.PUT, "/users/me", student, profile("Nome Novo", "390.533.447-05", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Nome Novo"))
                .andExpect(jsonPath("$.cpf").value("39053344705"))
                .andExpect(jsonPath("$.birthDate").value("1999-12-31"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist());

        call(HttpMethod.PUT, "/users/me", student, profile("Nome Novo", "39053344705", other.getEmail()))
                .andExpect(status().isConflict());
        call(HttpMethod.PUT, "/users/me", other, profile("Outro Nome", "39053344705", other.getEmail()))
                .andExpect(status().isConflict());
        call(HttpMethod.POST, "/auth/login", null, Map.of("email", email, "password", PASSWORD))
                .andExpect(status().isOk());
    }

    @Test
    void adminFiltraEContaSoOsAlunos() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        long before = json(call(HttpMethod.GET, "/users/count/students", admin, null)).asLong();
        User student = createUser(UserRole.STUDENT);

        assertEquals(before + 1, json(call(HttpMethod.GET, "/users/count/students", admin, null)).asLong());
        call(HttpMethod.GET, "/users?email=" + student.getEmail().toUpperCase(), admin, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[*].id", contains(student.getId().intValue())))
                .andExpect(jsonPath("$.conteudo[0].cpf").value(student.getCpf()))
                .andExpect(jsonPath("$.conteudo[0].fullName").value(student.getFullName()));
        call(HttpMethod.GET, "/users?active=false&email=" + student.getEmail(), admin, null)
                .andExpect(jsonPath("$.conteudo", empty()));
        call(HttpMethod.GET, "/users?email=" + admin.getEmail(), admin, null)
                .andExpect(jsonPath("$.conteudo", empty()));
    }

    @Test
    void statusDeAdminNaoPodeSerAlterado() throws Exception {
        User admin = createUser(UserRole.ADMIN);

        call(HttpMethod.PATCH, "/users/" + admin.getId() + "/status", admin, Map.of("active", false))
                .andExpect(status().isBadRequest());
        call(HttpMethod.PATCH, "/users/999999/status", admin, Map.of("active", false))
                .andExpect(status().isNotFound());
    }

    private Map<String, Object> profile(String name, String cpf, String email) {
        return Map.of("fullName", name, "cpf", cpf, "birthDate", "1999-12-31", "email", email);
    }
}
