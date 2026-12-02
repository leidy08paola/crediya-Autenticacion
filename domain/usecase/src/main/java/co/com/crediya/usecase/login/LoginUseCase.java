package co.com.crediya.usecase.login;

import co.com.crediya.model.user.User;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import co.com.crediya.model.user.gateways.PasswordVerifier;
import co.com.crediya.model.user.gateways.TokenIssuer;
import java.util.Locale;


@RequiredArgsConstructor
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordVerifier passwordEncoder;
    private final TokenIssuer tokenService;

    public String login(String correoElectronico, String clave) {
        User user = userRepository.findByCorreoElectronico(correoElectronico.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new BusinessException(ErrorCode.PASSWORD_INVALID));
        if (user.getPassword() == null || !passwordEncoder.matches(clave, user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_INVALID);
        }
        return tokenService.generateToken(user);
    }
}
