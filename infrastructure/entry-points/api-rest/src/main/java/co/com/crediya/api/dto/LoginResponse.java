package co.com.crediya.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta al iniciar sesión")
public record LoginResponse(
        String token
) {
}
