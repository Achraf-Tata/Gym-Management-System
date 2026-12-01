package gym3.model;

public record SignupDTO(String username, String email, String password) {
    @Override
    public String toString() {
        return "SignupDTO[username=" + username + ", email=" + email + "]";
    }
}
