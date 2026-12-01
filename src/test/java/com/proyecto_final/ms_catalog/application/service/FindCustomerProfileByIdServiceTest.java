package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.CustomerProfileNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.support.CustomerProfileMother;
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
@DisplayName("FindCustomerProfileByIdService")
class FindCustomerProfileByIdServiceTest {

    @Mock
    private CustomerProfileRepositoryPort customerProfileRepositoryPort;

    @InjectMocks
    private FindCustomerProfileByIdService findCustomerProfileByIdService;

    @Nested
    @DisplayName("findById")
    class FindById {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findById - perfil activo existe - retorna el perfil")
            void findById_activeProfileExists_returnsProfile() {
                // Arrange
                CustomerProfile profile = CustomerProfileMother.activeVipProfile();
                when(customerProfileRepositoryPort.findActiveById(profile.getId()))
                        .thenReturn(Maybe.just(profile));

                // Act
                TestObserver<CustomerProfile> testObserver =
                        findCustomerProfileByIdService.findById(profile.getId()).test();

                // Assert
                testObserver.assertComplete();
                CustomerProfile result = testObserver.values().get(0);
                assertNotNull(result);
                assertEquals(profile.getId(), result.getId());
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("findById - el perfil no existe o esta inactivo - "
                    + "lanza CustomerProfileNotFoundException")
            void findById_profileNotFoundOrInactive_throwsCustomerProfileNotFoundException() {
                // Arrange
                when(customerProfileRepositoryPort.findActiveById(CustomerProfileMother.VALID_PROFILE_ID))
                        .thenReturn(Maybe.empty());

                // Act
                TestObserver<CustomerProfile> testObserver = findCustomerProfileByIdService
                        .findById(CustomerProfileMother.VALID_PROFILE_ID)
                        .test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof CustomerProfileNotFoundException
                                && ((CustomerProfileNotFoundException) error).getProfileId()
                                .equals(CustomerProfileMother.VALID_PROFILE_ID)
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
                when(customerProfileRepositoryPort.findActiveById(CustomerProfileMother.VALID_PROFILE_ID))
                        .thenReturn(Maybe.error(databaseError));

                // Act
                TestObserver<CustomerProfile> testObserver = findCustomerProfileByIdService
                        .findById(CustomerProfileMother.VALID_PROFILE_ID)
                        .test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}
