package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.support.AccountTypeParameterMother;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.subscribers.TestSubscriber;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FindAllAccountTypeParametersService")
class FindAllAccountTypeParametersServiceTest {

    @Mock
    private AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;

    @InjectMocks
    private FindAllAccountTypeParametersService findAllAccountTypeParametersService;

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findAll - hay parametros activos - retorna el flujo con los parametros")
            void findAll_activeParametersExist_returnsFlowWithParameters() {
                // Arrange
                AccountTypeParameter savings = AccountTypeParameterMother.activeSavingsParameter();
                when(accountTypeParameterRepositoryPort.findAllActive()).thenReturn(Flowable.just(savings));

                // Act
                TestSubscriber<AccountTypeParameter> testSubscriber =
                        findAllAccountTypeParametersService.findAll().test();

                // Assert
                testSubscriber.assertComplete();
                testSubscriber.assertValueCount(1);
            }
        }

        @Nested
        @Tag("rare-case")
        @DisplayName("Casos poco frecuentes")
        class RareCases {

            @Test
            @DisplayName("findAll - no hay parametros activos - retorna un flujo vacio sin error")
            void findAll_noActiveParameters_returnsEmptyFlowWithoutError() {
                // Arrange
                when(accountTypeParameterRepositoryPort.findAllActive()).thenReturn(Flowable.empty());

                // Act
                TestSubscriber<AccountTypeParameter> testSubscriber =
                        findAllAccountTypeParametersService.findAll().test();

                // Assert
                testSubscriber.assertComplete();
                testSubscriber.assertNoErrors();
                testSubscriber.assertValueCount(0);
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("findAll - el repositorio falla con error no declarado - propaga el error")
            void findAll_repositoryFailsWithUnexpectedError_propagatesError() {
                // Arrange
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(accountTypeParameterRepositoryPort.findAllActive()).thenReturn(Flowable.error(databaseError));

                // Act
                TestSubscriber<AccountTypeParameter> testSubscriber =
                        findAllAccountTypeParametersService.findAll().test();

                // Assert
                testSubscriber.assertError(databaseError);
            }
        }
    }
}
