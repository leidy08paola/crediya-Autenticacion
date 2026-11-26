package co.com.crediya.jpa;

import co.com.crediya.jpa.entity.UserEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.Optional;

public interface JPARepository extends CrudRepository<UserEntity, Long>, QueryByExampleExecutor<UserEntity> {

    boolean existsByCorreoElectronico(String correoElectronico);

    Optional<UserEntity> findByCorreoElectronico(String correoElectronico);

    Optional<UserEntity> findByDocumentoIdentidad(String documentoIdentidad);
}