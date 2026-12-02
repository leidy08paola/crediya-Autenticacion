package co.com.crediya.model.user.gateways;
public interface PasswordVerifier {
    boolean matches(String rawPassword, String encodedPassword);
}
