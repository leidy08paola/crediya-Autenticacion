package co.com.crediya.jpa;

import co.com.crediya.jpa.entity.UserEntity;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.exception.BusinessException;
import co.com.crediya.model.user.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JPARepositoryAdapterTest {

    private static final String EMAIL = "ana.lopez@crediya.com";
    private static final Long GENERATED_ID = 1L;

    @Mock
    private JPARepository repository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private JPARepositoryAdapter adapter;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .nombres("Ana")
                .apellidos("López")
                .correoElectronico(EMAIL)
                .salarioBase(new BigDecimal("3500000"))
                .build();
    }

    @Test
    @DisplayName("Guarda el usuario y devuelve el id generado")
    void shouldSaveUserAndReturnGeneratedId() {
        when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            entity.setId(GENERATED_ID);
            return entity;
        });

        User result = adapter.save(user);

        assertEquals(GENERATED_ID, result.getId());
        assertEquals(EMAIL, result.getCorreoElectronico());
    }

    @Test
    @DisplayName("Codifica la contraseña antes de guardar")
    void shouldEncodePasswordBeforeSaving() {
        when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-secreta123");
        user.setPassword("secreta123");

        adapter.save(user);

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(repository).save(captor.capture());
        assertEquals("hashed-secreta123", captor.getValue().getPassword());
    }

    @Test
    @DisplayName("Busca un usuario por documento de identidad")
    void shouldFindUserByDocumentoIdentidad() {
        UserEntity entity = UserEntity.builder().documentoIdentidad(EMAIL).build();
        when(repository.findByDocumentoIdentidad(EMAIL)).thenReturn(Optional.of(entity));

        assertTrue(adapter.findByDocumentoIdentidad(EMAIL).isPresent());
    }

    @Test
    @DisplayName("Devuelve true cuando el correo ya existe")
    void shouldReturnTrueWhenEmailExists() {
        when(repository.existsByCorreoElectronico(EMAIL)).thenReturn(true);

        assertTrue(adapter.existsByCorreoElectronico(EMAIL));
    }

    @Test
    @DisplayName("Devuelve false cuando el correo no existe")
    void shouldReturnFalseWhenEmailDoesNotExist() {
        when(repository.existsByCorreoElectronico(EMAIL)).thenReturn(false);

        assertFalse(adapter.existsByCorreoElectronico(EMAIL));
    }

    @Test
    @DisplayName("Traduce la violación de unicidad a una excepción de negocio")
    void shouldThrowBusinessExceptionWhenUniqueConstraintIsViolated() {
        when(repository.save(any(UserEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicado",
                        new java.sql.SQLException("duplicate key value violates unique constraint", "23505")));

        BusinessException exception = assertThrows(BusinessException.class, () -> adapter.save(user));

        assertEquals(ErrorCode.USER_ALREADY_EXISTS, exception.getErrorCode());
    }

    @Test
    @DisplayName("Propaga la violación de integridad sin traducir cuando no es única")
    void shouldPropagateDataIntegrityViolationWhenNotUniqueViolation() {
        when(repository.save(any(UserEntity.class)))
                .thenThrow(new DataIntegrityViolationException("violación de NOT NULL",
                        new java.sql.SQLException("null value in column violates not-null", "23502")));

        assertThrows(DataIntegrityViolationException.class, () -> adapter.save(user));
    }
}