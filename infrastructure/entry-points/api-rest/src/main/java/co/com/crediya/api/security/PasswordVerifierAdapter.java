package co.com.crediya.api.security;
import co.com.crediya.model.user.gateways.PasswordVerifier;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
@Component
@RequiredArgsConstructor
public class PasswordVerifierAdapter implements PasswordVerifier {
    private final PasswordEncoder passwordEncoder;
    public boolean matches(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
