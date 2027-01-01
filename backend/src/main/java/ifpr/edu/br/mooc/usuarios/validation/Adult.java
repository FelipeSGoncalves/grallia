package ifpr.edu.br.mooc.usuarios.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Data de nascimento de quem já fez 18 anos. Nulo passa: a obrigatoriedade é outra regra.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = Adult.Validator.class)
public @interface Adult {

    int AGE = 18;

    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<Adult, LocalDate> {

        // O servidor pode estar em UTC, e o aniversário começa à meia-noite daqui
        private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

        @Override
        public boolean isValid(LocalDate birthDate, ConstraintValidatorContext context) {
            return birthDate == null || isAdult(birthDate, LocalDate.now(ZONE));
        }

        static boolean isAdult(LocalDate birthDate, LocalDate today) {
            return !birthDate.plusYears(AGE).isAfter(today);
        }
    }
}
