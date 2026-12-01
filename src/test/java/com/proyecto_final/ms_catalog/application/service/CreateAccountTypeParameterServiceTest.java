package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.DuplicateAccountTypeParameterException;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateAccountTypeParameterService")
class CreateAccountTypeParameterServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    @Mock
    private AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;

    private CreateAccountTypeParameterService createAccountTypeParameterService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        createAccountTypeParameterService = new CreateAccountTypeParameterService(
                accountTypeParameterRepositoryPort, clock);
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("create - tipo de cuenta sin parametro activo - crea el parametro")
            void create_accountTypeWithNoActiveParameter_createsParameter() {
                // Arrange
                CreateAccountTypeParameterDto dto = AccountTypeParameterMother.createSavingsDto();
                when(accountTypeParameterRepositoryPort.existsActiveByAccountType(dto.accountType()))
                        .thenReturn(Single.just(false));
                when(accountTypeParameterRepositoryPort.save(any(AccountTypeParameter.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        createAccountTypeParameterService.create(dto).test();

                // Assert
                testObserver.assertComplete();
                AccountTypeParameter saved = testObserver.values().get(0);
                assertNotNull(saved);
                assertAll(
                        () -> assertEquals(AccountTypeEnum.SAVINGS, saved.getAccountType()),
                        () -> assertEquals(0, BigDecimal.ZERO.compareTo(saved.getMinimumOpeningAmount())),
                        () -> assertTrue(saved.isActive()),
                        () -> assertEquals(FIXED_INSTANT, saved.getCreatedAt())
                );
            }
        }

        @Nested
        @Tag("rare-case")
        @DisplayName("Casos poco frecuentes")
        class RareCases {

            @Test
            @DisplayName("create - monto minimo de apertura en cero - lo acepta y crea el parametro")
            void create_zeroMinimumOpeningAmount_acceptsItAndCreatesParameter() {
                // Arrange: el monto minimo de apertura puede ser cero, no es un caso de error
                CreateAccountTypeParameterDto dto = CreateAccountTypeParameterDto.builder()
                        .accountType(AccountTypeEnum.CHECKING)
                        .minimumOpeningAmount(BigDecimal.ZERO)
                        .freeMonthlyTransactionLimit(0)
                        .extraTransactionFee(new BigDecimal("2.00"))
                        .build();
                when(accountTypeParameterRepositoryPort.existsActiveByAccountType(dto.accountType()))
                        .thenReturn(Single.just(false));
                when(accountTypeParameterRepositoryPort.save(any(AccountTypeParameter.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        createAccountTypeParameterService.create(dto).test();

                // Assert
                testObserver.assertComplete();
                testObserver.assertValueCount(1);
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("create - ya existe un parametro activo para el tipo de cuenta - "
                    + "lanza DuplicateAccountTypeParameterException sin guardar")
            void create_duplicateActiveParameter_throwsDuplicateWithoutSaving() {
                // Arrange
                CreateAccountTypeParameterDto dto = AccountTypeParameterMother.createSavingsDto();
                when(accountTypeParameterRepositoryPort.existsActiveByAccountType(dto.accountType()))
                        .thenReturn(Single.just(true));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        createAccountTypeParameterService.create(dto).test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof DuplicateAccountTypeParameterException
                                && ((DuplicateAccountTypeParameterException) error).getAccountType()
                                == AccountTypeEnum.SAVINGS
                );
                verify(accountTypeParameterRepositoryPort, never()).save(any());
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("create - la verificacion de duplicado falla con error no declarado - "
                    + "propaga el error sin guardar")
            void create_existsCheckFailsWithUnexpectedError_propagatesErrorWithoutSaving() {
                // Arrange
                CreateAccountTypeParameterDto dto = AccountTypeParameterMother.createSavingsDto();
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(accountTypeParameterRepositoryPort.existsActiveByAccountType(dto.accountType()))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        createAccountTypeParameterService.create(dto).test();

                // Assert
                testObserver.assertError(databaseError);
                verify(accountTypeParameterRepositoryPort, never()).save(any());
            }
        }
    }
}
