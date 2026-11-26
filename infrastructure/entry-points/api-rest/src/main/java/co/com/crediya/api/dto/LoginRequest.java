package co.com.crediya.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para iniciar sesión (correo y clave)")
public record LoginRequest(
        @NotBlank(message = "El campo correo_electronico es obligatorio")
        @Size(max = 150, message = "El campo correo_electronico no puede superar 150 caracteres")
        @JsonProperty("correo_electronico") String correoElectronico,

        @NotBlank(message = "El campo clave es obligatorio")
        @Size(max = 255, message = "El campo clave no puede superar 255 caracteres")
        @JsonProperty("clave") String clave
) {
}
