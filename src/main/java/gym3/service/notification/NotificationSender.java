package gym3.service.notification;

public interface NotificationSender {

    boolean send(String recipient, String subject, String body);

    default boolean sendOtp(String recipient, String otpCode) {
        return send(recipient, "Verification Code", "Your verification code is: " + otpCode);
    }

    default boolean sendWelcome(String recipient, String accountName) {
        return send(recipient, "Welcome to Gym Management System",
                "Hello " + accountName + ",\n\n"
                        + "Your Gym Management System account has been created successfully.\n\n"
                        + "Best regards,\nThe Fitness Club");
    }

    default boolean sendPaymentConfirmation(String recipient, String memberName) {
        return send(recipient, "Payment received",
                "Dear " + memberName + ",\n\nYour payment has been received. Thank you for your membership.\n\nRegards,\nThe Fitness Club");
    }

    default boolean sendPasswordUpdated(String recipient, String username) {
        return send(recipient, "Password Successfully Updated",
                "Hello " + username + ",\n\n"
                        + "Your account password has been updated.\n"
                        + "If you did not make this change, please contact an administrator immediately.\n\n"
                        + "Best regards,\nThe Fitness Club");
    }
}
