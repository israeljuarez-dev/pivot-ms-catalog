package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindAccountTypeParameterByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.AccountTypeParameterNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.support.AccountTypeParameterMother;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateAccountTypeParameterService")
class UpdateAccountTypeParameterServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-02-01T10:00:00Z");

    @Mock
    private FindAccountTypeParameterByIdUseCase findAccountTypeParameterByIdUseCase;

    @Mock
    private AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;

    private UpdateAccountTypeParameterService updateAccountTypeParameterService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        updateAccountTypeParameterService = new UpdateAccountTypeParameterService(
                findAccountTypeParameterByIdUseCase, accountTypeParameterRepositoryPort, clock);
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("update - parametro existente - actualiza sus valores")
            void update_existingParameter_updatesItsValues() {
                // Arrange
                AccountTypeParameter existing = AccountTypeParameterMother.activeSavingsParameter();
                UpdateAccountTypeParameterDto dto = AccountTypeParameterMother.updateSavingsDto(existing.getId());
                when(findAccountTypeParameterByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(accountTypeParameterRepositoryPort.save(any(AccountTypeParameter.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        updateAccountTypeParameterService.update(dto).test();

                // Assert
                testObserver.assertComplete();
                AccountTypeParameter result = testObserver.values().get(0);
                assertNotNull(result);
                assertEquals(new BigDecimal("50.00"), result.getMinimumOpeningAmount());
                assertEquals(8, result.getFreeMonthlyTransactionLimit());
                assertEquals(FIXED_INSTANT, result.getUpdatedAt());
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("update - el parametro no existe - propaga AccountTypeParameterNotFoundException "
                    + "sin guardar")
            void update_parameterNotFound_propagatesNotFoundWithoutSaving() {
                // Arrange
                UpdateAccountTypeParameterDto dto =
                        AccountTypeParameterMother.updateSavingsDto(AccountTypeParameterMother.VALID_PARAMETER_ID);
                when(findAccountTypeParameterByIdUseCase.findById(dto.parameterId()))
                        .thenReturn(Single.error(
                                new AccountTypeParameterNotFoundException(dto.parameterId())));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        updateAccountTypeParameterService.update(dto).test();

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
            @DisplayName("update - el guardado falla con error no declarado - propaga el error")
            void update_saveFailsWithUnexpectedError_propagatesError() {
                // Arrange
                AccountTypeParameter existing = AccountTypeParameterMother.activeSavingsParameter();
                UpdateAccountTypeParameterDto dto = AccountTypeParameterMother.updateSavingsDto(existing.getId());
                RuntimeException databaseError = new RuntimeException("Mongo write timeout");
                when(findAccountTypeParameterByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(accountTypeParameterRepositoryPort.save(any(AccountTypeParameter.class)))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        updateAccountTypeParameterService.update(dto).test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}
