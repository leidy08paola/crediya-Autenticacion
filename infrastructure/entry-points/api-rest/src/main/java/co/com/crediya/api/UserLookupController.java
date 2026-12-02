package co.com.crediya.api;
import co.com.crediya.api.dto.UserResponse;
import co.com.crediya.api.mapper.UserDtoMapper;
import co.com.crediya.model.user.Role;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import co.com.crediya.usecase.finduser.FindUserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@Slf4j
@RestController
@RequestMapping("/internal/usuarios")
@RequiredArgsConstructor
public class UserLookupController {
    private final FindUserUseCase findUserUseCase;
    private final TokenService tokenService;
    @GetMapping("/{documento}")
    public UserResponse find(@PathVariable("documento") String documento, @RequestHeader("Authorization") String authorization) {
        Map<String, String> claims = tokenService.validateToken(authorization);
        Role role = Role.valueOf(claims.get("rol"));
        if (role == Role.CLIENTE && !documento.equals(claims.get("doc"))) {
            throw new BusinessException(ErrorCode.ROLE_NOT_AUTHORIZED);
        }
        log.info("Consulta interna de usuario para solicitud de préstamo");
        return UserDtoMapper.toResponse(findUserUseCase.findByDocument(documento));
    }
}
