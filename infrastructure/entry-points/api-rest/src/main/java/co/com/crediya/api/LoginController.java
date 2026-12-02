package co.com.crediya.api;

import co.com.crediya.usecase.login.LoginUseCase;
import co.com.crediya.api.dto.LoginRequest;
import co.com.crediya.api.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/login")
@RequiredArgsConstructor
@Tag(name = "Login", description = "Inicio de sesión de usuarios")
public class LoginController {

    private final LoginUseCase loginUseCase;

    @PostMapping
    @Operation(summary = "Iniciar sesión con correo y clave")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Solicitud de inicio de sesión recibida");
        String token = loginUseCase.login(request.correoElectronico(), request.clave());
        log.info("Inicio de sesión exitoso");
        return ResponseEntity.ok(new LoginResponse(token));
    }
}
