package ifpr.edu.br.mooc.catalogo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
class CourseStatusConverter implements AttributeConverter<CourseStatus, String> {

    @Override
    public String convertToDatabaseColumn(CourseStatus status) {
        return status == null ? null : status.getCode();
    }

    @Override
    public CourseStatus convertToEntityAttribute(String code) {
        return code == null ? null : CourseStatus.fromCode(code);
    }
}
