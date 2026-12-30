package ifpr.edu.br.mooc.catalogo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * Etapas da aprovação de um curso. Só um curso aprovado pode ficar visível.
 */
@Getter
@RequiredArgsConstructor
public enum CourseStatus {
    DRAFT("rascunho"),
    IN_REVIEW("analise"),
    APPROVED("aprovado"),
    REJECTED("reprovado");

    private final String code;

    public static CourseStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid course status: " + code));
    }
}
