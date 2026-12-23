package no.uyqn.json;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ElementKind;
import java.util.ArrayList;

record Violation(String field, String message) {
    static Violation of(ConstraintViolation<?> violation) {
        var path = violation.getPropertyPath();
        var fields = new ArrayList<String>();

        for (var step : path) {
            if (step.getKind() == ElementKind.PROPERTY) {
                fields.add(step.getName());
            }
        }

        var field = String.join(".", fields);
        return new Violation(field, violation.getMessage());
    }

    static Violation notAValidValue(String field) {
        return new Violation(field, "is not a valid value");
    }
}
