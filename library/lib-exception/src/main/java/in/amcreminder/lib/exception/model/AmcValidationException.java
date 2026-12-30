package in.amcreminder.lib.exception.model;

import lombok.Getter;
import org.springframework.validation.FieldError;

import java.util.List;

@Getter
public class AmcValidationException extends RuntimeException {
    private final List<FieldError> fieldErrors;

    public AmcValidationException(List<FieldError> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }

    public AmcValidationException(String targetClassName, String propertyName, String message) {
        this(List.of(new FieldError(targetClassName, propertyName, message)));
    }
}
