package co.com.crediya.api;

import co.com.crediya.usecase.login.LoginUseCase;
import co.com.crediya.api.dto.LoginRequest;
import co.com.crediya.api.dto.LoginResponse;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    private static final String CORREO = "ana@crediya.com";
    private static final String CLAVE = "Secreta123";
    private static final String TOKEN = "token-generado";

    @Mock
    private LoginUseCase loginUseCase;

    @InjectMocks
    private LoginController loginController;

    private LoginRequest request;

    @BeforeEach
    void setUp() {
        request = new LoginRequest(CORREO, CLAVE);
    }

    @Test
    @DisplayName("Responde 200 con el token al iniciar sesión")
    void shouldReturnTokenOnSuccessfulLogin() {
        when(loginUseCase.login(CORREO, CLAVE)).thenReturn(TOKEN);

        ResponseEntity<LoginResponse> response = loginController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(TOKEN, response.getBody().token());
    }

    @Test
    @DisplayName("Propaga la excepción de negocio al fallar el login")
    void shouldPropagateBusinessException() {
        when(loginUseCase.login(CORREO, CLAVE))
                .thenThrow(new BusinessException(ErrorCode.PASSWORD_INVALID));

        assertThrows(BusinessException.class, () -> loginController.login(request));
    }
}
