package ifpr.edu.br.mooc;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.TestPropertySource;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Desligada por padrão: ver PublicExposureTest
@TestPropertySource(properties = "API_DOCS_ENABLED=true")
class ApiDocsTest extends IntegrationTest {

    @Test
    void documentacaoDaApiAbreQuandoLigada() throws Exception {
        call(HttpMethod.GET, "/v3/api-docs", null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/auth/login']").exists());
        call(HttpMethod.GET, "/swagger-ui/index.html", null, null).andExpect(status().isOk());
    }
}
