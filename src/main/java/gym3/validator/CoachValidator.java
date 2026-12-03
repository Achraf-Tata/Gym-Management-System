package gym3.validator;

import gym3.util.ValidationUtils;

public class CoachValidator {

    public ValidationResult validate(String coachId, String name, String address, String gender, String phone, String status) {
        if (ValidationUtils.isBlank(coachId)) {
            return ValidationResult.fail("Coach ID is required.");
        }
        if (ValidationUtils.isBlank(name)) {
            return ValidationResult.fail("Coach name is required.");
        }
        if (ValidationUtils.isBlank(address)) {
            return ValidationResult.fail("Coach address is required.");
        }
        if (ValidationUtils.isBlank(gender)) {
            return ValidationResult.fail("Coach gender is required.");
        }
        if (ValidationUtils.isBlank(phone)) {
            return ValidationResult.fail("Coach phone is required.");
        }
        if (ValidationUtils.isBlank(status)) {
            return ValidationResult.fail("Coach status is required.");
        }
        return ValidationResult.ok();
    }
}
