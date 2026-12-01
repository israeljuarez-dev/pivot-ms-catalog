package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindAccountTypeParameterByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.AccountTypeParameterNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.support.AccountTypeParameterMother;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteAccountTypeParameterService")
class DeleteAccountTypeParameterServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-03-01T10:00:00Z");

    @Mock
    private FindAccountTypeParameterByIdUseCase findAccountTypeParameterByIdUseCase;

    @Mock
    private AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;

    @Captor
    private ArgumentCaptor<AccountTypeParameter> parameterCaptor;

    private DeleteAccountTypeParameterService deleteAccountTypeParameterService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        deleteAccountTypeParameterService = new DeleteAccountTypeParameterService(
                findAccountTypeParameterByIdUseCase, accountTypeParameterRepositoryPort, clock);
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("delete - parametro activo existente - lo guarda inactivo y completa")
            void delete_existingActiveParameter_savesItInactiveAndCompletes() {
                // Arrange
                AccountTypeParameter existing = AccountTypeParameterMother.activeSavingsParameter();
                when(findAccountTypeParameterByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(accountTypeParameterRepositoryPort.save(any(AccountTypeParameter.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<Void> testObserver = deleteAccountTypeParameterService.delete(existing.getId()).test();

                // Assert
                testObserver.assertComplete();
                testObserver.assertNoErrors();
                verify(accountTypeParameterRepositoryPort).save(parameterCaptor.capture());
                AccountTypeParameter saved = parameterCaptor.getValue();
                assertAll(
                        () -> assertEquals(existing.getId(), saved.getId()),
                        () -> assertFalse(saved.isActive()),
                        () -> assertEquals(FIXED_INSTANT, saved.getUpdatedAt())
                );
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("delete - el parametro no existe - propaga AccountTypeParameterNotFoundException "
                    + "sin guardar")
            void delete_parameterNotFound_propagatesNotFoundWithoutSaving() {
                // Arrange
                when(findAccountTypeParameterByIdUseCase.findById(AccountTypeParameterMother.VALID_PARAMETER_ID))
                        .thenReturn(Single.error(new AccountTypeParameterNotFoundException(
                                AccountTypeParameterMother.VALID_PARAMETER_ID)));

                // Act
                TestObserver<Void> testObserver = deleteAccountTypeParameterService
                        .delete(AccountTypeParameterMother.VALID_PARAMETER_ID)
                        .test();

                // Assert
                testObserver.assertError(AccountTypeParameterNotFoundException.class);
                verify(accountTypeParameterRepositoryPort, never()).save(any());
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("delete - el guardado falla con error no declarado - propaga el error")
            void delete_saveFailsWithUnexpectedError_propagatesError() {
                // Arrange
                AccountTypeParameter existing = AccountTypeParameterMother.activeSavingsParameter();
                RuntimeException databaseError = new RuntimeException("Mongo write timeout");
                when(findAccountTypeParameterByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(accountTypeParameterRepositoryPort.save(any(AccountTypeParameter.class)))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<Void> testObserver =
                        deleteAccountTypeParameterService.delete(existing.getId()).test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}
