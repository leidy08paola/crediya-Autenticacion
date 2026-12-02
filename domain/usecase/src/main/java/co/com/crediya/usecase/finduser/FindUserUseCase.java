package co.com.crediya.usecase.finduser;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor
public class FindUserUseCase {
    private final UserRepository userRepository;
    public User findByDocument(String document) {
        return userRepository.findByDocumentoIdentidad(document)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
