package co.com.crediya.model.user.gateways;
import co.com.crediya.model.user.User;
public interface TokenIssuer {
    String generateToken(User user);
}
