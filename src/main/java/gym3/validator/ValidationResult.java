package gym3.validator;

import java.util.List;

public class ValidationResult {

    private final List<String> errorMessages;

    private ValidationResult(List<String> errorMessages) {
        this.errorMessages = List.copyOf(errorMessages);
    }

    public static ValidationResult ok() {
        return new ValidationResult(List.of());
    }

    public static ValidationResult fail(String errorMessage) {
        return new ValidationResult(List.of(errorMessage));
    }

    static ValidationResult fromErrors(List<String> errorMessages) {
        return new ValidationResult(errorMessages);
    }

    public boolean isValid() {
        return errorMessages.isEmpty();
    }

    public String getErrorMessage() {
        return isValid() ? "" : errorMessages.get(0);
    }

    public List<String> getErrorMessages() {
        return errorMessages;
    }
}
