package co.com.crediya;
import co.com.crediya.model.user.Role;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import java.net.URI;
import java.net.http.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_hu04;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driverClassName=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.databasePlatform=org.hibernate.dialect.H2Dialect", "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:db/V1__schema.sql",
        "jwt.secret=integration-secret-012345678901234567890", "bootstrap.admin.enabled=false"})
class AuthHttpIntegrationTest {
    @Value("${local.server.port}") private int port;
    @Autowired private UserRepository users;
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    @BeforeEach void seedAdmin() {
        if (!users.existsByCorreoElectronico("admin@test.com")) users.save(User.builder()
                .documentoIdentidad("900").nombres("Admin").apellidos("Test").correoElectronico("admin@test.com")
                .salarioBase(BigDecimal.ZERO).password("Admin123").rol(Role.ADMIN).build());
        if (!users.existsByCorreoElectronico("asesor@test.com")) users.save(User.builder()
                .documentoIdentidad("901").nombres("Asesor").apellidos("Test").correoElectronico("asesor@test.com")
                .salarioBase(BigDecimal.ZERO).password("Asesor123").rol(Role.ASESOR).build());
    }
    private HttpResponse<String> post(String path, String body, String token) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:"+port+path))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) builder.header("Authorization", "Bearer "+token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
    private String login(String email, String password) throws Exception {
        var response = post("/api/v1/login", mapper.writeValueAsString(java.util.Map.of("correo_electronico",email,"clave",password)), null);
        assertEquals(200,response.statusCode(),response.body());
        return mapper.readTree(response.body()).path("token").asText();
    }
    private String customer(String document, String email) {
        return "{\"documento_identidad\":\""+document+"\",\"nombres\":\"Ana\",\"apellidos\":\"López\",\"correo_electronico\":\""+email+"\",\"salario_base\":3500000,\"password\":\"Cliente123\"}";
    }
    @Test void registrationLoginOwnershipAndRoles() throws Exception {
        assertEquals(401,post("/api/v1/usuarios",customer("100","ana@test.com"),null).statusCode());
        String admin = login("  ADMIN@Test.COM  ","Admin123");
        var created = post("/api/v1/usuarios",customer("100","ana@test.com"),admin);
        assertEquals(201,created.statusCode(),created.body());
        assertFalse(created.body().contains("password"));
        assertEquals(409,post("/api/v1/usuarios",customer("101","ana@test.com"),admin).statusCode());
        String customer = login("ana@test.com","Cliente123");
        assertEquals(403,post("/api/v1/usuarios",customer("102","otro@test.com"),customer).statusCode());
        var own = client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/internal/usuarios/100"))
                .header("Authorization","Bearer "+customer).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,own.statusCode());
        var other = client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/internal/usuarios/900"))
                .header("Authorization","Bearer "+customer).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(403,other.statusCode());
        var oldHu7 = client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/v1/usuarios/100"))
                .header("Authorization","Bearer "+admin).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(404,oldHu7.statusCode());
    }
    @Test void advisorCanRegisterAndBadInputIsControlled() throws Exception {
        String advisor = login("asesor@test.com","Asesor123");
        assertEquals(201,post("/api/v1/usuarios",customer("200","asesorcliente@test.com"),advisor).statusCode());
        assertEquals(400,post("/api/v1/usuarios",customer("201","bad-email"),advisor).statusCode());
        assertEquals(400,post("/api/v1/usuarios",customer("202","alto@test.com").replace("3500000","15000000.01"),advisor).statusCode());
        assertEquals(400,post("/api/v1/usuarios","{",advisor).statusCode());
        assertEquals(401,post("/api/v1/login","{\"correo_electronico\":\"admin@test.com\",\"clave\":\"incorrecta\"}",null).statusCode());
        assertEquals(401,post("/api/v1/usuarios",customer("203","mal@test.com"),"a.b.c").statusCode());
    }
}
