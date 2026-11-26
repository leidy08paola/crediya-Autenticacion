package co.com.crediya.api;

import co.com.crediya.model.user.Role;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import co.com.crediya.model.user.gateways.TokenIssuer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

@Component
public class TokenService implements TokenIssuer {
    private final byte[] secret;
    private final ObjectMapper mapper = new ObjectMapper();
    public TokenService(@Value("${jwt.secret}") String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT_SECRET debe tener al menos 32 bytes");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }
    @Override
    public String generateToken(User user) {
        try {
            String header = encode(mapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String body = encode(mapper.writeValueAsBytes(Map.of(
                    "sub", user.getCorreoElectronico(), "rol", user.getRol().name(),
                    "doc", user.getDocumentoIdentidad() == null ? "" : user.getDocumentoIdentidad(),
                    "exp", Instant.now().getEpochSecond() + 3600)));
            return header + "." + body + "." + encode(sign(header + "." + body));
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo emitir el token", ex);
        }
    }
    public Set<Role> validateAndGetRoles(String authorization) {
        return Set.of(Role.valueOf(validateToken(authorization).get("rol")));
    }
    public Map<String, String> validateToken(String authorization) {
        try {
            if (authorization == null || !authorization.startsWith("Bearer ")) throw invalid();
            String[] parts = authorization.substring(7).trim().split("\\.", -1);
            if (parts.length != 3) throw invalid();
            if (!MessageDigest.isEqual(sign(parts[0] + "." + parts[1]), Base64.getUrlDecoder().decode(parts[2]))) throw invalid();
            JsonNode header = mapper.readTree(Base64.getUrlDecoder().decode(parts[0]));
            JsonNode body = mapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (!"HS256".equals(header.path("alg").asText()) || !"JWT".equals(header.path("typ").asText())) throw invalid();
            if (!body.path("exp").isIntegralNumber() || body.path("exp").asLong() <= Instant.now().getEpochSecond()) throw invalid();
            String sub = body.path("sub").asText("");
            String role = body.path("rol").asText("");
            if (sub.isBlank()) throw invalid();
            Role.valueOf(role);
            return Map.of("sub", sub, "rol", role, "doc", body.path("doc").asText(""));
        } catch (Exception ex) {
            throw invalid();
        }
    }
    private BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_TOKEN); }
    private byte[] sign(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }
    private String encode(byte[] bytes) { return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
}
