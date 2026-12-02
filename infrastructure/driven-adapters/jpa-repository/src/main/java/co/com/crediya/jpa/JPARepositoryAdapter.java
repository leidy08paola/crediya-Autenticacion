package co.com.crediya.jpa;

import co.com.crediya.jpa.entity.UserEntity;
import co.com.crediya.jpa.mapper.UserEntityMapper;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class JPARepositoryAdapter implements UserRepository {

    private static final String UNIQUE_VIOLATION_SQL_STATE = "23505";

    private final JPARepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User save(User user) {
        log.info("Guardando usuario en base de datos");
        try {
            UserEntity saved = repository.save(UserEntityMapper.toEntity(encodePasswordIfPresent(user)));
            log.info("Usuario guardado con id {}", saved.getId());
            return UserEntityMapper.toDomain(saved);
        } catch (DataIntegrityViolationException ex) {
            if (isUniqueViolation(ex)) {
                log.warn("Violación de unicidad al guardar el usuario");
                throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
            }
            log.error("Violación de integridad distinta de unicidad al guardar el usuario");
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCorreoElectronico(String correoElectronico) {
        log.debug("Verificando si el correo ya está registrado");
        return repository.existsByCorreoElectronico(correoElectronico);
    }

    @Override
    public Optional<User> findByCorreoElectronico(String correoElectronico) {
        log.debug("Buscando usuario por correo electrónico");
        return repository.findByCorreoElectronico(correoElectronico)
                .map(UserEntityMapper::toDomain);
    }

    @Override
    public Optional<User> findByDocumentoIdentidad(String documentoIdentidad) {
        log.debug("Buscando usuario por documento de identidad");
        return repository.findByDocumentoIdentidad(documentoIdentidad)
                .map(UserEntityMapper::toDomain);
    }

    private User encodePasswordIfPresent(User user) {
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            return user;
        }
        if (user.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }
        return user.toBuilder().password(passwordEncoder.encode(user.getPassword())).build();
    }

    private boolean isUniqueViolation(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof SQLException sqlException
                    && UNIQUE_VIOLATION_SQL_STATE.equals(sqlException.getSQLState())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}