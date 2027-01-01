package ifpr.edu.br.mooc.usuarios;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegalDocumentsTest {

    /**
     * Com versões diferentes, ninguém consegue se cadastrar.
     */
    @Test
    void siteEApiUsamAMesmaVersaoDosTermos() throws Exception {
        String site = Files.readString(Path.of("../frontend/src/lib/legal.ts"));

        assertTrue(site.contains("version: \"" + LegalDocuments.VERSION + "\""));
    }
}
