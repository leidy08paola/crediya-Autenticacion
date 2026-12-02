package co.com.crediya.usecase.login;

import co.com.crediya.model.user.Role;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import co.com.crediya.model.user.gateways.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import co.com.crediya.model.user.gateways.PasswordVerifier;
import co.com.crediya.model.user.gateways.TokenIssuer;
import co.com.crediya.usecase.login.LoginUseCase;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    private static final String CORREO = "ana@crediya.com";
    private static final String CLAVE = "Secreta123";
    private static final String TOKEN = "jwt-token";

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordVerifier passwordEncoder;
    @Mock
    private TokenIssuer tokenService;

    @InjectMocks
    private LoginUseCase useCase;

    @Test
    @DisplayName("Retorna el token cuando el correo existe y la clave es correcta")
    void shouldReturnTokenWhenUserAndPasswordMatch() {
        User user = User.builder().correoElectronico(CORREO).password("hasheada").rol(Role.ADMIN).build();
        when(userRepository.findByCorreoElectronico(CORREO)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(CLAVE, "hasheada")).thenReturn(true);
        when(tokenService.generateToken(user)).thenReturn(TOKEN);

        assertEquals(TOKEN, useCase.login("  ANA@Crediya.COM  ", CLAVE));
    }

    @Test
    @DisplayName("Rechaza cuando el usuario no existe")
    void shouldFailWhenUserIsNotFound() {
        when(userRepository.findByCorreoElectronico(CORREO)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.login(CORREO, CLAVE));
        assertEquals(ErrorCode.PASSWORD_INVALID, exception.getErrorCode());
    }

    @Test
    @DisplayName("Rechaza cuando la clave es incorrecta")
    void shouldFailWhenPasswordIsWrong() {
        User user = User.builder().correoElectronico(CORREO).password("hasheada").build();
        when(userRepository.findByCorreoElectronico(CORREO)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(CLAVE, "hasheada")).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.login(CORREO, CLAVE));
        assertEquals(ErrorCode.PASSWORD_INVALID, exception.getErrorCode());
    }
}
