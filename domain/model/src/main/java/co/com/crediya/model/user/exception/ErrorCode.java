package co.com.crediya.model.user.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    INVALID_PASSWORD("La contraseña admite máximo 72 bytes UTF-8"),
    INVALID_TOKEN("Token ausente, inválido o expirado"),
    INVALID_SALARY("El salario base debe estar entre %s y %s"),
    EMAIL_ALREADY_REGISTERED("El correo electrónico ya está registrado"),
    USER_ALREADY_EXISTS("Ya existe un usuario con los datos proporcionados"),
    USER_NOT_FOUND("El usuario con el correo proporcionado no existe"),
    PASSWORD_INVALID("Correo o clave incorrectos"),
    ROLE_NOT_AUTHORIZED("El rol del usuario no tiene permiso para realizar esta acción");

    private final String message;

    ErrorCode(String message) {
        this.message = message;
    }
}