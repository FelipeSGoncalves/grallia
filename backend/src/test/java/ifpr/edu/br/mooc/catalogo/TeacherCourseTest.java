package ifpr.edu.br.mooc.catalogo;

import ifpr.edu.br.mooc.IntegrationTest;
import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TeacherCourseTest extends IntegrationTest {

    private User admin;
    private User teacher;
    private User student;

    @BeforeEach
    void setUp() {
        admin = createUser(UserRole.ADMIN);
        teacher = createUser(UserRole.TEACHER);
        student = createUser(UserRole.STUDENT);
    }

    @Test
    void cursoSoEntraNoCatalogoDepoisDaAprovacao() throws Exception {
        long id = createDraft();
        JsonNode draft = course(teacher, id);
        assertEquals("rascunho", draft.get("situacao").asString());
        assertFalse(draft.get("visivel").asBoolean());
        assertEquals(teacher.getFullName(), draft.get("nomeProfessor").asString());

        requestReview(teacher, id).andExpect(status().isBadRequest());
        addLesson(teacher, id, "Primeira aula");
        requestReview(teacher, id).andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("analise"));
        requestReview(teacher, id).andExpect(status().isConflict());

        call(HttpMethod.GET, "/courses/" + id, null, null).andExpect(status().isNotFound());
        call(HttpMethod.GET, "/courses/" + id, student, null).andExpect(status().isNotFound());
        call(HttpMethod.GET, "/courses/" + id + "/lessons", null, null).andExpect(status().isNotFound());
        call(HttpMethod.POST, "/enrollments", student, Map.of("cursoId", id)).andExpect(status().isNotFound());
        assertFalse(listed("/courses?size=1000", null, id));
        assertFalse(listed("/courses?size=1000&status=analise", student, id));
        assertTrue(listed("/courses?size=1000&status=analise", admin, id));

        review(admin, id, "aprovado", null).andExpect(status().isOk()).andExpect(jsonPath("$.visivel").value(true));
        assertTrue(listed("/courses?size=1000", null, id));
        enroll(student, id);
    }

    @Test
    void cursoDevolvidoMostraOMotivoEVoltaParaAnalise() throws Exception {
        long id = createInReview();
        review(admin, id, "reprovado", " ").andExpect(status().isBadRequest());
        review(admin, id, "reprovado", "Falta a descrição das aulas").andExpect(status().isOk());

        JsonNode rejected = course(teacher, id);
        assertEquals("reprovado", rejected.get("situacao").asString());
        assertEquals("Falta a descrição das aulas", rejected.get("motivoDevolucao").asString());

        update(teacher, id, "Nome corrigido", 12).andExpect(status().isOk());
        requestReview(teacher, id).andExpect(status().isOk()).andExpect(jsonPath("$.motivoDevolucao").isEmpty());
        review(admin, id, "aprovado", null).andExpect(status().isOk());
        review(admin, id, "reprovado", "Tarde demais").andExpect(status().isConflict());
    }

    @Test
    void emAnaliseOProfessorNaoAltera() throws Exception {
        long id = createInReview();
        long lessonId = course(teacher, id).get("aulas").get(0).get("id").asLong();

        update(teacher, id, "Outro nome", 10).andExpect(status().isConflict());
        call(HttpMethod.POST, "/courses/" + id + "/lessons", teacher, lesson()).andExpect(status().isConflict());
        call(HttpMethod.PUT, "/courses/" + id + "/lessons/" + lessonId, teacher, lesson()).andExpect(status().isConflict());
        call(HttpMethod.DELETE, "/courses/" + id + "/lessons/" + lessonId, teacher, null).andExpect(status().isConflict());
        uploadThumbnail(teacher, id).andExpect(status().isConflict());
        update(admin, id, "Corrigido pelo admin", 10).andExpect(status().isOk());

        cancelReview(teacher, id).andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("rascunho"));
        cancelReview(teacher, id).andExpect(status().isConflict());
        review(admin, id, "aprovado", null).andExpect(status().isConflict());
        update(teacher, id, "Outro nome", 10).andExpect(status().isOk());
    }

    @Test
    void depoisDePublicadoOProfessorSoNaoMudaOQueSaiNoCertificado() throws Exception {
        long id = createInReview();
        review(admin, id, "aprovado", null).andExpect(status().isOk());

        update(teacher, id, "Outro nome", 10).andExpect(status().isBadRequest());
        update(teacher, id, "Curso do professor", 200).andExpect(status().isBadRequest());
        // Pede para ficar privado e trocar o professor, mas só a descrição muda
        update(teacher, id, "Curso do professor", 10).andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Descrição nova"))
                .andExpect(jsonPath("$.visivel").value(true))
                .andExpect(jsonPath("$.nomeProfessor").value(teacher.getFullName()));
        addLesson(teacher, id, "Aula nova");
        uploadThumbnail(teacher, id).andExpect(status().isOk());
        call(HttpMethod.PATCH, "/courses/" + id, teacher, Map.of("visivel", false)).andExpect(status().isForbidden());

        update(admin, id, "Nome do admin", 20).andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeProfessor").value("Outra pessoa"));
    }

    @Test
    void adminTiraDoCatalogoEOProfessorContinuaVendo() throws Exception {
        long id = createInReview();
        review(admin, id, "aprovado", null).andExpect(status().isOk());
        call(HttpMethod.PATCH, "/courses/" + id, admin, Map.of("visivel", false)).andExpect(status().isOk());

        JsonNode hidden = course(teacher, id);
        assertEquals("aprovado", hidden.get("situacao").asString());
        assertFalse(hidden.get("visivel").asBoolean());
        requestReview(teacher, id).andExpect(status().isConflict());
    }

    @Test
    void publicarPeloPainelTambemAprova() throws Exception {
        long id = createDraft();
        call(HttpMethod.PATCH, "/courses/" + id, admin, Map.of("visivel", true)).andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("aprovado"));
    }

    @Test
    void professorNaoMexeNoCursoDosOutros() throws Exception {
        long adminCourse = createCourse(admin, 1);
        long lessonId = course(admin, adminCourse).get("aulas").get(0).get("id").asLong();
        long otherDraft = createDraft();
        User intruder = createUser(UserRole.TEACHER);

        for (long id : new long[]{adminCourse, otherDraft}) {
            update(intruder, id, "Curso de teste", 40).andExpect(status().isForbidden());
            call(HttpMethod.POST, "/courses/" + id + "/lessons", intruder, lesson()).andExpect(status().isForbidden());
            call(HttpMethod.PATCH, "/courses/" + id + "/lessons/reorder", intruder,
                    Map.of("aulas", List.of(Map.of("id", lessonId, "ordemAula", 1)))).andExpect(status().isForbidden());
            uploadThumbnail(intruder, id).andExpect(status().isForbidden());
            requestReview(intruder, id).andExpect(status().isForbidden());
            cancelReview(intruder, id).andExpect(status().isForbidden());
            review(intruder, id, "aprovado", null).andExpect(status().isForbidden());
        }
        call(HttpMethod.PUT, "/courses/" + adminCourse + "/lessons/" + lessonId, intruder, lesson())
                .andExpect(status().isForbidden());
        call(HttpMethod.DELETE, "/courses/" + adminCourse + "/lessons/" + lessonId, intruder, null)
                .andExpect(status().isForbidden());
        call(HttpMethod.GET, "/courses/" + otherDraft, intruder, null).andExpect(status().isNotFound());

        assertFalse(listed("/courses?size=1000&mine=true", intruder, adminCourse));
        assertFalse(listed("/courses?size=1000", intruder, otherDraft));
        assertTrue(listed("/courses?size=1000&mine=true", teacher, otherDraft));
        call(HttpMethod.GET, "/courses?mine=true", null, null).andExpect(status().isUnauthorized());
        review(student, otherDraft, "aprovado", null).andExpect(status().isForbidden());
    }

    @Test
    void professorFazCursosMasNaoOProprio() throws Exception {
        long own = createInReview();
        review(admin, own, "aprovado", null).andExpect(status().isOk());
        call(HttpMethod.POST, "/enrollments", teacher, Map.of("cursoId", own)).andExpect(status().isBadRequest());

        long other = createCourse(admin, 1);
        long enrollmentId = enroll(teacher, other);
        completeLesson(teacher, enrollmentId, course(teacher, other).get("aulas").get(0).get("id").asLong());
        assertTrue(course(teacher, other).get("inscricaoInfo").get("concluido").asBoolean());
    }

    private long createDraft() throws Exception {
        return json(call(HttpMethod.POST, "/courses", teacher, body("Curso do professor", 10))
                .andExpect(status().isCreated())).get("id").asLong();
    }

    private long createInReview() throws Exception {
        long id = createDraft();
        addLesson(teacher, id, "Primeira aula");
        requestReview(teacher, id).andExpect(status().isOk());
        return id;
    }

    private ResultActions requestReview(User user, long id) throws Exception {
        return call(HttpMethod.POST, "/courses/" + id + "/review-request", user, null);
    }

    private ResultActions cancelReview(User user, long id) throws Exception {
        return call(HttpMethod.DELETE, "/courses/" + id + "/review-request", user, null);
    }

    private ResultActions review(User user, long id, String status, String reason) throws Exception {
        return call(HttpMethod.PATCH, "/courses/" + id + "/review", user,
                reason == null ? Map.of("status", status) : Map.of("status", status, "motivo", reason));
    }

    private ResultActions update(User user, long id, String name, int workload) throws Exception {
        Map<String, Object> body = new HashMap<>(body(name, workload));
        body.put("descricao", "Descrição nova");
        body.put("visivel", false);
        return call(HttpMethod.PUT, "/courses/" + id, user, body);
    }

    private ResultActions uploadThumbnail(User user, long id) throws Exception {
        return mockMvc.perform(multipart("/courses/" + id + "/thumbnail")
                .file(new MockMultipartFile("thumbnail", "capa.png", "image/png", new byte[]{1}))
                .cookie(sessionOf(user)));
    }

    private static Map<String, Object> body(String name, int workload) {
        return Map.of("nome", name, "descricao", "Descrição", "areaConhecimentoId", 1,
                "nomeProfessor", "Outra pessoa", "cargaHoraria", workload);
    }

    private static Map<String, Object> lesson() {
        return Map.of("titulo", "Aula alterada", "descricao", "Descrição", "urlVideo", "https://www.youtube.com/watch?v=abc");
    }

    private boolean listed(String path, User user, long id) throws Exception {
        JsonNode courses = json(call(HttpMethod.GET, path, user, null).andExpect(status().isOk())).get("conteudo");
        return StreamSupport.stream(courses.spliterator(), false).anyMatch(item -> item.get("id").asLong() == id);
    }
}
