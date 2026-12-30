package ifpr.edu.br.mooc.usuarios.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum TeacherRequestStatus {
    ANALYSIS("analise"),
    APPROVED("aprovado"),
    REJECTED("reprovado");

    private final String code;

    public static TeacherRequestStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid teacher request status: " + code));
    }
}
