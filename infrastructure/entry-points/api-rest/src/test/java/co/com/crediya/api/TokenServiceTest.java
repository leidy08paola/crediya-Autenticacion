package co.com.crediya.api;

import co.com.crediya.model.user.Role;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    private static final String SECRET = "secreto-de-prueba-para-tokens-0123456789";

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(SECRET);
    }

    @Test
    @DisplayName("Un token generado valida y devuelve el rol del usuario")
    void shouldGenerateTokenThatValidatesAndReturnsRoles() {
        String token = tokenService.generateToken(user("5001", Role.CLIENTE));

        assertEquals(Set.of(Role.CLIENTE), tokenService.validateAndGetRoles("Bearer " + token));
    }

    @Test
    @DisplayName("Un token válido devuelve sub, rol y documento")
    void shouldValidateTokenAndReturnClaims() {
        String token = tokenService.generateToken(user("5001", Role.ASESOR));

        Map<String, String> claims = tokenService.validateToken("Bearer " + token);

        assertEquals("ana@x.com", claims.get("sub"));
        assertEquals("ASESOR", claims.get("rol"));
        assertEquals("5001", claims.get("doc"));
    }

    @Test
    @DisplayName("Sin documento en el usuario, el claim doc va vacío")
    void shouldEmitEmptyDocWhenUserHasNoDocument() {
        String token = tokenService.generateToken(user(null, Role.CLIENTE));

        assertEquals("", tokenService.validateToken("Bearer " + token).get("doc"));
    }

    @Test
    @DisplayName("Rechaza cabeceras ausentes o tokens mal formados")
    void shouldRejectInvalidOrTamperedTokens() {
        assertRejected(() -> tokenService.validateToken(null));
        assertRejected(() -> tokenService.validateToken(""));
        assertRejected(() -> tokenService.validateToken("Token abc"));
        assertRejected(() -> tokenService.validateToken("Bearer "));
        assertRejected(() -> tokenService.validateToken("Bearer abc"));
        assertRejected(() -> tokenService.validateToken("Bearer a.b.c"));
    }

    @Test
    @DisplayName("Rechaza un token cuyo contenido fue alterado y conserva la firma original")
    void shouldRejectTamperedTokenInValidateToken() {
        String token = tokenService.generateToken(user("5001", Role.CLIENTE));
        String[] parts = token.split("\\.");
        String evilPayload = b64("{\"sub\":\"ana@x.com\",\"rol\":\"ADMIN\",\"doc\":\"5001\",\"exp\":"
                + (Instant.now().getEpochSecond() + 3600) + "}");

        String tampered = "Bearer " + parts[0] + "." + evilPayload + "." + parts[2];

        assertRejected(() -> tokenService.validateToken(tampered));
    }

    @Test
    @DisplayName("Rechaza un token con firma válida pero vencido")
    void shouldRejectExpiredToken() throws Exception {
        String expired = forge("{\"sub\":\"ana@x.com\",\"rol\":\"CLIENTE\",\"doc\":\"5001\",\"exp\":"
                + (Instant.now().getEpochSecond() - 60) + "}");

        assertRejected(() -> tokenService.validateToken(expired));
    }

    @Test
    @DisplayName("Rechaza un token con firma válida pero sin expiración")
    void shouldRejectTokenWithoutExpiration() throws Exception {
        String noExp = forge("{\"sub\":\"ana@x.com\",\"rol\":\"CLIENTE\",\"doc\":\"5001\"}");

        assertRejected(() -> tokenService.validateToken(noExp));
    }

    @Test
    @DisplayName("Acepta un token firmado con el mismo secreto y vigente")
    void shouldAcceptForgedTokenWithValidSignatureAndFutureExpiration() throws Exception {
        String valid = forge("{\"sub\":\"ana@x.com\",\"rol\":\"CLIENTE\",\"doc\":\"5001\",\"exp\":"
                + (Instant.now().getEpochSecond() + 3600) + "}");

        assertEquals("5001", tokenService.validateToken(valid).get("doc"));
    }

    @Test
    @DisplayName("Un rol desconocido no concede ningún permiso")
    void shouldReturnNoRolesWhenRoleIsUnknown() throws Exception {
        String unknown = forge("{\"sub\":\"ana@x.com\",\"rol\":\"SUPERMAN\",\"doc\":\"5001\",\"exp\":"
                + (Instant.now().getEpochSecond() + 3600) + "}");

        assertRejected(() -> tokenService.validateAndGetRoles(unknown));
    }

    private static User user(String documento, Role rol) {
        return User.builder()
                .correoElectronico("ana@x.com")
                .documentoIdentidad(documento)
                .rol(rol)
                .build();
    }

    private static void assertRejected(Executable executable) {
        BusinessException ex = assertThrows(BusinessException.class, executable);
        assertEquals(ErrorCode.INVALID_TOKEN, ex.getErrorCode());
    }

    private static String b64(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String forge(String payloadJson) throws Exception {
        String header = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String body = b64(payloadJson);
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal((header + "." + body).getBytes(StandardCharsets.UTF_8)));
        return "Bearer " + header + "." + body + "." + signature;
    }
}