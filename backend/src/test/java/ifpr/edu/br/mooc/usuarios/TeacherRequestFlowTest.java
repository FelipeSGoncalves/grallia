package ifpr.edu.br.mooc.usuarios;

import ifpr.edu.br.mooc.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TeacherRequestFlowTest extends IntegrationTest {

    private User admin;
    private User student;

    @BeforeEach
    void setUp() {
        admin = createUser(UserRole.ADMIN);
        student = createUser(UserRole.STUDENT);
    }

    @Test
    void alunoPedeEViraProfessorNaMesmaSessao() throws Exception {
        call(HttpMethod.GET, "/teacher-requests/me", student, null).andExpect(status().isNoContent());
        long pending = pending();

        send("Redes de computadores").andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("analise"))
                .andExpect(jsonPath("$.fullName").value(student.getFullName()));
        assertEquals(pending + 1, pending());
        send("De novo").andExpect(status().isConflict());

        // A sessão é a de antes da aprovação: o perfil vem do banco
        call(HttpMethod.GET, "/courses?mine=true", student, null).andExpect(status().isOk());
        createCourseAs(student).andExpect(status().isForbidden());
        decide(student, "aprovado", null).andExpect(status().isOk());
        createCourseAs(student).andExpect(status().isCreated());

        call(HttpMethod.GET, "/users/me", student, null).andExpect(jsonPath("$.role").value("TEACHER"));
        assertEquals(pending, pending());
        send("Outra vez").andExpect(status().isBadRequest());
    }

    @Test
    void pedidoRecusadoMostraOMotivoEPodeSerRefeito() throws Exception {
        send("Quero ensinar").andExpect(status().isCreated());
        decide(student, "reprovado", "Conte mais sobre o curso").andExpect(status().isOk());

        call(HttpMethod.GET, "/teacher-requests/me", student, null)
                .andExpect(jsonPath("$.status").value("reprovado"))
                .andExpect(jsonPath("$.rejectionReason").value("Conte mais sobre o curso"));
        assertEquals(UserRole.STUDENT, role(student));

        send("Um curso de Linux").andExpect(status().isCreated())
                .andExpect(jsonPath("$.application.experience").value("Um curso de Linux"))
                .andExpect(jsonPath("$.rejectionReason").isEmpty());
    }

    @Test
    void adminRetiraOPerfilDeProfessor() throws Exception {
        send("Quero ensinar").andExpect(status().isCreated());
        decide(student, "aprovado", null).andExpect(status().isOk());
        long courseId = json(createCourseAs(student)).get("id").asLong();

        decide(student, "reprovado", null).andExpect(status().isOk());

        assertEquals(UserRole.STUDENT, role(student));
        createCourseAs(student).andExpect(status().isForbidden());
        call(HttpMethod.GET, "/courses/" + courseId, student, null).andExpect(status().isNotFound());
        call(HttpMethod.GET, "/courses/" + courseId, admin, null).andExpect(status().isOk());
    }

    @Test
    void soAdminVeEDecideOsPedidos() throws Exception {
        send("Quero ensinar").andExpect(status().isCreated());
        User other = createUser(UserRole.TEACHER);

        for (User user : new User[]{student, other}) {
            call(HttpMethod.GET, "/teacher-requests", user, null).andExpect(status().isForbidden());
            call(HttpMethod.GET, "/teacher-requests/count/pending", user, null).andExpect(status().isForbidden());
            call(HttpMethod.PATCH, "/teacher-requests/" + student.getId(), user, Map.of("status", "aprovado"))
                    .andExpect(status().isForbidden());
        }
        call(HttpMethod.POST, "/teacher-requests", admin, application("x")).andExpect(status().isForbidden());
        call(HttpMethod.GET, "/teacher-requests/me", null, null).andExpect(status().isUnauthorized());

        assertEquals("Quero ensinar", listed("analise", student).get("application").get("experience").asString());
        call(HttpMethod.GET, "/teacher-requests?status=outro", admin, null).andExpect(status().isBadRequest());
        decide(student, "analise", null).andExpect(status().isBadRequest());
        decide(other, "aprovado", null).andExpect(status().isNotFound());
        send(" ").andExpect(status().isBadRequest());
    }

    @Test
    void pedidoGuardaOsDadosEConfereOsCampos() throws Exception {
        for (String field : application("x").keySet()) {
            Map<String, Object> incomplete = application("x");
            incomplete.remove(field);
            call(HttpMethod.POST, "/teacher-requests", student, incomplete).andExpect(status().isBadRequest());
        }
        sendWith("profileUrl", "javascript:alert(1)").andExpect(status().isBadRequest());
        sendWith("educationLevel", "outro").andExpect(status().isBadRequest());
        sendWith("areaId", 9999).andExpect(status().isNotFound());

        sendWith("profileUrl", "https://lattes.cnpq.br/123").andExpect(status().isCreated())
                .andExpect(jsonPath("$.application.educationLevel").value("graduacao"))
                .andExpect(jsonPath("$.application.educationCourse").value("Redes de Computadores"))
                .andExpect(jsonPath("$.application.institution").value("Universidade de Teste"))
                .andExpect(jsonPath("$.application.area").value(
                        jdbc.queryForObject("SELECT nome FROM area_conhecimento WHERE id = 1", String.class)))
                .andExpect(jsonPath("$.application.profileUrl").value("https://lattes.cnpq.br/123"))
                .andExpect(jsonPath("$.application.courseTitle").value("Linux do zero"))
                .andExpect(jsonPath("$.application.courseSummary").value("Terminal, arquivos e serviços."));
    }

    private ResultActions sendWith(String field, Object value) throws Exception {
        Map<String, Object> body = application("Dou aulas há cinco anos");
        body.put(field, value);
        return call(HttpMethod.POST, "/teacher-requests", student, body);
    }

    @Test
    void professorPodeSerDesativado() throws Exception {
        User teacher = createUser(UserRole.TEACHER);

        call(HttpMethod.PATCH, "/users/" + teacher.getId() + "/status", admin, Map.of("active", false))
                .andExpect(status().isOk());
        call(HttpMethod.GET, "/users/me", teacher, null).andExpect(status().isUnauthorized());
    }

    private ResultActions send(String message) throws Exception {
        return call(HttpMethod.POST, "/teacher-requests", student, application(message));
    }

    private static Map<String, Object> application(String experience) {
        return new HashMap<>(Map.of(
                "educationLevel", "graduacao",
                "educationCourse", "Redes de Computadores",
                "institution", "Universidade de Teste",
                "areaId", 1,
                "experience", experience,
                "courseTitle", "Linux do zero",
                "courseSummary", "Terminal, arquivos e serviços."
        ));
    }

    private ResultActions decide(User user, String status, String reason) throws Exception {
        return call(HttpMethod.PATCH, "/teacher-requests/" + user.getId(), admin,
                reason == null ? Map.of("status", status) : Map.of("status", status, "rejectionReason", reason));
    }

    private ResultActions createCourseAs(User user) throws Exception {
        return call(HttpMethod.POST, "/courses", user, Map.of(
                "nome", "Curso", "descricao", "Descrição", "areaConhecimentoId", 1,
                "nomeProfessor", "Professora", "cargaHoraria", 10));
    }

    private long pending() throws Exception {
        return json(call(HttpMethod.GET, "/teacher-requests/count/pending", admin, null)).asLong();
    }

    private UserRole role(User user) {
        return userRepository.findById(user.getId()).orElseThrow().getUserRole();
    }

    private JsonNode listed(String status, User user) throws Exception {
        for (JsonNode item : json(call(HttpMethod.GET, "/teacher-requests?size=1000&status=" + status, admin, null)
                .andExpect(status().isOk())).get("conteudo")) {
            if (item.get("userId").asLong() == user.getId()) {
                return item;
            }
        }
        throw new AssertionError("Pedido não apareceu na lista");
    }
}
