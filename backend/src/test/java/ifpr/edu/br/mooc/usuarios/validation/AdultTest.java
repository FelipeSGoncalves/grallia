package ifpr.edu.br.mooc.usuarios.validation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdultTest {

    @Test
    void aceitaSoAPartirDoAniversarioDe18Anos() {
        LocalDate today = LocalDate.of(2027, 1, 1);

        assertTrue(Adult.Validator.isAdult(LocalDate.of(2009, 1, 1), today));
        assertFalse(Adult.Validator.isAdult(LocalDate.of(2009, 1, 2), today));
    }
}
