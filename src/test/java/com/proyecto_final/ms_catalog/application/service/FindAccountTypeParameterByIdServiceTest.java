package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.AccountTypeParameterNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.support.AccountTypeParameterMother;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.observers.TestObserver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FindAccountTypeParameterByIdService")
class FindAccountTypeParameterByIdServiceTest {

    @Mock
    private AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;

    @InjectMocks
    private FindAccountTypeParameterByIdService findAccountTypeParameterByIdService;

    @Nested
    @DisplayName("findById")
    class FindById {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findById - parametro activo existe - retorna el parametro")
            void findById_activeParameterExists_returnsParameter() {
                // Arrange
                AccountTypeParameter parameter = AccountTypeParameterMother.activeSavingsParameter();
                when(accountTypeParameterRepositoryPort.findActiveById(parameter.getId()))
                        .thenReturn(Maybe.just(parameter));

                // Act
                TestObserver<AccountTypeParameter> testObserver =
                        findAccountTypeParameterByIdService.findById(parameter.getId()).test();

                // Assert
                testObserver.assertComplete();
                AccountTypeParameter result = testObserver.values().get(0);
                assertNotNull(result);
                assertEquals(parameter.getId(), result.getId());
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("findById - el parametro no existe o esta inactivo - "
                    + "lanza AccountTypeParameterNotFoundException")
            void findById_parameterNotFoundOrInactive_throwsAccountTypeParameterNotFoundException() {
                // Arrange
                when(accountTypeParameterRepositoryPort.findActiveById(AccountTypeParameterMother.VALID_PARAMETER_ID))
                        .thenReturn(Maybe.empty());

                // Act
                TestObserver<AccountTypeParameter> testObserver = findAccountTypeParameterByIdService
                        .findById(AccountTypeParameterMother.VALID_PARAMETER_ID)
                        .test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof AccountTypeParameterNotFoundException
                                && ((AccountTypeParameterNotFoundException) error).getParameterId()
                                .equals(AccountTypeParameterMother.VALID_PARAMETER_ID)
                );
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("findById - el repositorio falla con error no declarado - propaga el error")
            void findById_repositoryFailsWithUnexpectedError_propagatesError() {
                // Arrange
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(accountTypeParameterRepositoryPort.findActiveById(AccountTypeParameterMother.VALID_PARAMETER_ID))
                        .thenReturn(Maybe.error(databaseError));

                // Act
                TestObserver<AccountTypeParameter> testObserver = findAccountTypeParameterByIdService
                        .findById(AccountTypeParameterMother.VALID_PARAMETER_ID)
                        .test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}
