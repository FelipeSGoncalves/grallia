package ifpr.edu.br.mooc.usuarios.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TeacherRequestStatusConverter implements AttributeConverter<TeacherRequestStatus, String> {

    @Override
    public String convertToDatabaseColumn(TeacherRequestStatus status) {
        return status == null ? null : status.getCode();
    }

    @Override
    public TeacherRequestStatus convertToEntityAttribute(String code) {
        return code == null ? null : TeacherRequestStatus.fromCode(code);
    }
}
