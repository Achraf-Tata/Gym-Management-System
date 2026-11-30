package gym3.validator;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class MemberValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    public ValidationResult validate(String email, String memberId, String name, String address,
                                     String phone, String gender, String schedule,
                                     LocalDate startDate, LocalDate endDate, String status) {
        if (email == null || email.trim().isEmpty() || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return ValidationResult.fail("A valid email address is required.");
        }
        if (memberId == null || memberId.trim().isEmpty()) {
            return ValidationResult.fail("Member ID is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.fail("Member name is required.");
        }
        if (address == null || address.trim().isEmpty()) {
            return ValidationResult.fail("Member address is required.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            return ValidationResult.fail("Member phone is required.");
        }
        if (gender == null || gender.trim().isEmpty()) {
            return ValidationResult.fail("Member gender is required.");
        }
        if (schedule == null || schedule.trim().isEmpty()) {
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
        if (status == null || status.trim().isEmpty()) {
            return ValidationResult.fail("Member status is required.");
        }
        return ValidationResult.ok();
    }
}
