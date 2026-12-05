package gym3.service.notification;

public interface NotificationSender {

    boolean send(String recipient, String subject, String body);

    default boolean sendOtp(String recipient, String otpCode) {
        return send(recipient, "Welcome", "your varification code is " + otpCode);
    }

    default boolean sendWelcome(String recipient, String accountName) {
        return send(recipient, "Welcome to Arnob's Project - TestBot2",
                "Dear " + accountName + ",\n\n"
                        + "I would like to extend a warm welcome to Arnob's project on behalf of Testbot2. "
                        + "My name is TestBot2, and I am here to assist you in any way I can.\n\n"
                        + "Thank you\n\nBest regards,\nTestBot2");
    }

    default boolean sendPaymentConfirmation(String recipient, String memberName) {
        return send(recipient, "Payment received",
                "Dear " + memberName + ",\n\nYour payment has been received. Thank you for your membership.\n\nRegards,\nThe Fitness Club");
    }

    default boolean sendPasswordUpdated(String recipient, String username) {
        return send(recipient, "Password Successfully Updated",
                "Dear " + username + ",\n\n"
                        + "I am writing to confirm that your password has been successfully updated for your account.\n\n"
                        + "If you did not make this change, please contact our customer support team immediately at javabot1@gmail.com to report any suspicious activity.\n\n"
                        + "If you have any further questions or concerns, please do not hesitate to reach out to us. Thank you\n\n"
                        + "Best regards,\njavabot1");
    }
}
