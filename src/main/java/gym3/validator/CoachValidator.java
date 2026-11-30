package gym3.validator;

public class CoachValidator {

    public ValidationResult validate(String coachId, String name, String address, String gender, String phone, String status) {
        if (coachId == null || coachId.trim().isEmpty()) {
            return ValidationResult.fail("Coach ID is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.fail("Coach name is required.");
        }
        if (address == null || address.trim().isEmpty()) {
            return ValidationResult.fail("Coach address is required.");
        }
        if (gender == null || gender.trim().isEmpty()) {
            return ValidationResult.fail("Coach gender is required.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            return ValidationResult.fail("Coach phone is required.");
        }
        if (status == null || status.trim().isEmpty()) {
            return ValidationResult.fail("Coach status is required.");
        }
        return ValidationResult.ok();
    }
}
