package gym3.validator;

import gym3.util.ValidationUtils;

import java.time.LocalDate;

public class MemberValidator {

    public ValidationResult validate(String email, String memberId, String name, String address,
                                     String phone, String gender, String schedule,
                                     LocalDate startDate, LocalDate endDate, String status) {
        if (!ValidationUtils.isValidEmail(email)) {
            return ValidationResult.fail("A valid email address is required.");
        }
        if (ValidationUtils.isBlank(memberId)) {
            return ValidationResult.fail("Member ID is required.");
        }
        if (ValidationUtils.isBlank(name)) {
            return ValidationResult.fail("Member name is required.");
        }
        if (ValidationUtils.isBlank(address)) {
            return ValidationResult.fail("Member address is required.");
        }
        if (ValidationUtils.isBlank(phone)) {
            return ValidationResult.fail("Member phone is required.");
        }
        if (ValidationUtils.isBlank(gender)) {
            return ValidationResult.fail("Member gender is required.");
        }
        if (ValidationUtils.isBlank(schedule)) {
            return ValidationResult.fail("Member schedule is required.");
        }
        if (startDate == null) {
            return ValidationResult.fail("Start date is required.");
        }
        if (endDate == null) {
            return ValidationResult.fail("End date is required.");
        }
        if (endDate.isBefore(startDate)) {
            return ValidationResult.fail("End date must be after start date.");
        }
        if (ValidationUtils.isBlank(status)) {
            return ValidationResult.fail("Member status is required.");
        }
        return ValidationResult.ok();
    }
}
