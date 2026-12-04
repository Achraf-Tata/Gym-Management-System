package gym3.util;

import gym3.exception.ValidationException;

import java.util.regex.Pattern;

public final class ValidationUtils {

    public static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
    public static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-() ]{7,20}$");

    private ValidationUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return !isBlank(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isPositiveNumber(String value) {
        if (isBlank(value)) {
            return false;
        }
        try {
            return isPositiveAmount(Double.parseDouble(value.trim()));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isPositiveAmount(double value) {
        return Double.isFinite(value) && value > 0;
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (isBlank(value)) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }
}
