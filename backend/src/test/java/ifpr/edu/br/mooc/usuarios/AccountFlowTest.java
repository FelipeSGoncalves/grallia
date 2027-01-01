package ifpr.edu.br.mooc.usuarios;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import ifpr.edu.br.mooc.IntegrationTest;
import ifpr.edu.br.mooc.usuarios.service.InactiveAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.JsonNode;

import java.io.ByteArrayInputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Direitos da pessoa sobre os próprios dados: cópia, correção e exclusão.
 */
class AccountFlowTest extends IntegrationTest {

    @Autowired
    private InactiveAccountService inactiveAccountService;

    @Test
    void exclusaoApagaTudoMasOPdfContinuaVerificavel() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        User student = createUser(UserRole.STUDENT);
        byte[] pdf = earnCertificate(admin, student);
        String code = certificateCode(pdf);

        call(HttpMethod.POST, "/users/me/deletion", student, Map.of("password", "Errada123"))
                .andExpect(status().isBadRequest());
        call(HttpMethod.GET, "/certificates/validate/code/" + code, null, null)
                .andExpect(jsonPath("$.isValid").value(true));

        call(HttpMethod.POST, "/users/me/deletion", student, Map.of("password", PASSWORD))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("jwt_token", 0));

        assertFalse(userRepository.existsById(student.getId()));
        assertEquals(0, count("SELECT COUNT(*) FROM inscricao WHERE usuario_id = ?", student.getId()));
        assertEquals(0, count("SELECT COUNT(*) FROM certificado WHERE id = ?", code));
        call(HttpMethod.GET, "/users/me", student, null).andExpect(status().isUnauthorized());
        call(HttpMethod.GET, "/certificates/validate/code/" + code, null, null)
                .andExpect(jsonPath("$.isValid").value(false));
        mockMvc.perform(multipart("/certificates/validate/pdf").file(
                        new MockMultipartFile("file", "certificado.pdf", MediaType.APPLICATION_PDF_VALUE, pdf)))
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.studentName").value(student.getFullName()));
    }

    @Test
    void cursosDoProfessorExcluidoContinuamSemONomeDele() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        User teacher = createUser(UserRole.TEACHER);
        long courseId = createCourse(admin, 1);
        jdbc.update("UPDATE curso SET responsavel_id = ?, nome_professor = ? WHERE id = ?",
                teacher.getId(), teacher.getFullName(), courseId);
        assertEquals("Curso de teste", data(teacher).get("cursosQueEnsina").get(0).get("curso").asString());

        call(HttpMethod.POST, "/users/me/deletion", teacher, Map.of("password", PASSWORD))
                .andExpect(status().isNoContent());

        assertEquals("Equipe Grallia",
                jdbc.queryForObject("SELECT nome_professor FROM curso WHERE id = ?", String.class, courseId));
        assertEquals(1, count("SELECT COUNT(*) FROM curso WHERE id = ? AND responsavel_id IS NULL", courseId));
    }

    @Test
    void arquivoTrazSoOsDadosDaPropriaPessoaESemASenha() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        User student = createUser(UserRole.STUDENT);
        String code = certificateCode(earnCertificate(admin, student));

        JsonNode data = data(student);

        assertEquals(student.getEmail(), data.get("conta").get("email").asString());
        assertEquals("2000-01-01", data.get("conta").get("dataNascimento").asString());
        assertEquals("Curso de teste", data.get("cursosQueEstuda").get(0).get("curso").asString());
        assertEquals(LESSON_SECONDS,
                data.get("cursosQueEstuda").get(0).get("aulas").get(0).get("segundosAssistidos").asInt());
        assertEquals(1, data.get("certificados").get("solicitacoes").size());
        assertEquals(code, data.get("certificados").get("emitidos").get(0).get("codigo").asString());
        assertFalse(data.toString().contains("$2a$"));

        JsonNode other = data(createUser(UserRole.STUDENT));
        assertTrue(other.get("cursosQueEstuda").isEmpty());
        assertTrue(other.get("certificados").get("emitidos").isEmpty());
        call(HttpMethod.GET, "/users/me/data", null, null).andExpect(status().isUnauthorized());
    }

    @Test
    void soAAdministracaoCorrigeONome() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        User student = createUser(UserRole.STUDENT);
        String path = "/users/" + student.getId() + "/name";

        call(HttpMethod.PATCH, path, student, Map.of("fullName", "Outro Nome")).andExpect(status().isForbidden());
        call(HttpMethod.PATCH, path, admin, Map.of("fullName", " ")).andExpect(status().isBadRequest());
        call(HttpMethod.PATCH, path, admin, Map.of("fullName", "Nome Corrigido"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Nome Corrigido"));
        assertEquals("Nome Corrigido", userRepository.findById(student.getId()).orElseThrow().getFullName());
    }

    @Test
    void contaDaAdministracaoNaoPodeSerExcluidaNemRenomeada() throws Exception {
        User admin = createUser(UserRole.ADMIN);

        call(HttpMethod.POST, "/users/me/deletion", admin, Map.of("password", PASSWORD))
                .andExpect(status().isBadRequest());
        call(HttpMethod.PATCH, "/users/" + admin.getId() + "/name", admin, Map.of("fullName", "Outro Nome"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void semEmailConfiguradoNenhumaContaParadaEApagada() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        User student = createUser(UserRole.STUDENT);
        jdbc.update("""
                UPDATE usuario SET ultimo_acesso_em = now() - interval '900 days',
                    aviso_inatividade_em = now() - interval '60 days' WHERE id = ?
                """, student.getId());

        inactiveAccountService.run();

        assertTrue(userRepository.existsById(student.getId()));
        call(HttpMethod.GET, "/admin/email", admin, null).andExpect(jsonPath("$.enabled").value(false));
        call(HttpMethod.POST, "/admin/email/test", admin, null).andExpect(status().isServiceUnavailable());
        // O banco é o mesmo dos testes com e-mail
        userRepository.deleteById(student.getId());
    }

    private byte[] earnCertificate(User admin, User student) throws Exception {
        long courseId = createCourse(admin, 1);
        long enrollmentId = enroll(student, courseId);
        long lessonId = course(student, courseId).get("aulas").get(0).get("id").asLong();
        completeLesson(student, enrollmentId, lessonId);
        jdbc.update("UPDATE solicitacao_certificado SET status = 'aprovado' WHERE inscricao_id = ?", enrollmentId);
        return call(HttpMethod.POST, "/certificates/generate", student, Map.of("enrollmentId", enrollmentId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
    }

    private String certificateCode(byte[] pdf) throws Exception {
        try (PdfDocument document = new PdfDocument(new PdfReader(new ByteArrayInputStream(pdf)))) {
            return document.getDocumentInfo().getMoreInfo("CertificateId");
        }
    }

    private JsonNode data(User user) throws Exception {
        return json(call(HttpMethod.GET, "/users/me/data", user, null).andExpect(status().isOk()));
    }

    private int count(String sql, Object id) {
        return jdbc.queryForObject(sql, Integer.class, id);
    }
}
