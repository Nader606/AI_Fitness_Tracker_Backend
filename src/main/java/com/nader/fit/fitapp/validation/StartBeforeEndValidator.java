package com.nader.fit.fitapp.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.time.Instant;

public class StartBeforeEndValidator implements ConstraintValidator<StartBeforeEnd, Object> {

    private String startFieldName;
    private String endFieldName;
    private String message;

    @Override
    public void initialize(StartBeforeEnd constraintAnnotation) {
        this.startFieldName = constraintAnnotation.startField();
        this.endFieldName = constraintAnnotation.endField();
        this.message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;
        try {
            Field startField = value.getClass().getDeclaredField(startFieldName);
            Field endField = value.getClass().getDeclaredField(endFieldName);
            startField.setAccessible(true);
            endField.setAccessible(true);
            Object start = startField.get(value);
            Object end = endField.get(value);
            if (start == null || end == null) return true; // handled by @NotNull if required

            if (start instanceof Instant s && end instanceof Instant e) {
                boolean ok = s.isBefore(e);
                if (!ok) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(message)
                            .addPropertyNode(endFieldName)
                            .addConstraintViolation();
                }
                return ok;
            }
            return true;
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            return true;
        }
    }
}


