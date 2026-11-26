package co.com.crediya.config;
import co.com.crediya.model.user.Role;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import java.math.BigDecimal;
import java.util.Locale;
@Configuration
@Profile("local")
@ConditionalOnProperty(prefix = "bootstrap.staff", name = "enabled", havingValue = "true")
public class LocalStaffConfig {
    @Bean ApplicationRunner localStaff(UserRepository repository, Environment env) {
        return args -> {
            String email = env.getRequiredProperty("BOOTSTRAP_STAFF_EMAIL").trim().toLowerCase(Locale.ROOT);
            String password = env.getRequiredProperty("BOOTSTRAP_STAFF_PASSWORD");
            String document = env.getRequiredProperty("BOOTSTRAP_STAFF_DOCUMENT");
            Role role = Role.valueOf(env.getProperty("BOOTSTRAP_STAFF_ROLE", "ADMIN"));
            if (role != Role.ADMIN && role != Role.ASESOR) throw new IllegalArgumentException("El aprovisionamiento local solo admite ADMIN o ASESOR");
            if (email.isBlank() || password.isBlank() || document.isBlank()) throw new IllegalArgumentException("Complete los datos del personal local");
            if (!repository.existsByCorreoElectronico(email)) repository.save(User.builder()
                    .documentoIdentidad(document).nombres(role.name()).apellidos("Local")
                    .correoElectronico(email).salarioBase(BigDecimal.ZERO).password(password).rol(role).build());
        };
    }
}
