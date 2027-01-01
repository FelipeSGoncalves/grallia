package ifpr.edu.br.mooc.usuarios;

import ifpr.edu.br.mooc.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * O que um visitante qualquer consegue ver ou provocar quando o site está na internet.
 */
@ExtendWith(OutputCaptureExtension.class)
class PublicExposureTest extends IntegrationTest {

    @Test
    void senhaRecusadaNoCadastroNaoVaiParaOLog(CapturedOutput output) throws Exception {
        call(HttpMethod.POST, "/users/register", null, registration("senhafracasecreta", "recusada@teste.com"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());

        assertFalse(output.getAll().contains("senhafracasecreta"));
        assertFalse(output.getAll().contains("recusada@teste.com"));
    }

    @Test
    void emailNaoVaiParaOLogNoCadastroNemNoLogin(CapturedOutput output) throws Exception {
        call(HttpMethod.POST, "/users/register", null, registration(PASSWORD, "sigilo@teste.com"))
                .andExpect(status().isCreated());
        call(HttpMethod.POST, "/auth/login", null, Map.of("email", "sigilo@teste.com", "password", "Errada123"))
                .andExpect(status().isUnauthorized());
        call(HttpMethod.POST, "/auth/login", null, Map.of("email", "sigilo@teste.com", "password", PASSWORD))
                .andExpect(status().isOk());

        assertFalse(output.getAll().contains("sigilo@teste.com"));
    }

    @Test
    void camposMaioresQueOBancoSaoRecusadosComoErroDeValidacao() throws Exception {
        Map<String, Object> body = registration("Aa1" + "x".repeat(80), "a".repeat(60) + "@exemplo-longo.com.br");
        body.put("fullName", "N".repeat(101));

        call(HttpMethod.POST, "/users/register", null, body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.fullName").exists());
    }

    @Test
    void documentacaoDaApiFicaDesligadaPorPadrao() throws Exception {
        call(HttpMethod.GET, "/v3/api-docs", null, null).andExpect(status().isNotFound());
        call(HttpMethod.GET, "/swagger-ui/index.html", null, null).andExpect(status().isNotFound());
    }

    @Test
    void soOSiteConfiguradoPodeUsarASessaoDeOutraOrigem() throws Exception {
        mockMvc.perform(options("/courses").header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mockMvc.perform(options("/courses").header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    private Map<String, Object> registration(String password, String email) {
        return new HashMap<>(Map.of("fullName", "Aluna Nova", "birthDate", "2000-01-01",
                "email", email, "password", password, "acceptedTermsVersion", LegalDocuments.VERSION));
    }
}
