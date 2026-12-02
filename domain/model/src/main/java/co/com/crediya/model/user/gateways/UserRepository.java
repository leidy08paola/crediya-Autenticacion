package co.com.crediya.model.user.gateways;

import co.com.crediya.model.user.User;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    boolean existsByCorreoElectronico(String correoElectronico);

    Optional<User> findByCorreoElectronico(String correoElectronico);

    Optional<User> findByDocumentoIdentidad(String documentoIdentidad);
}