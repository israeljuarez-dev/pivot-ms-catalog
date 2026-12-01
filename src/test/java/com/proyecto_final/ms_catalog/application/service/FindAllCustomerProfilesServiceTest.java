package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.support.CustomerProfileMother;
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
@DisplayName("FindAllCustomerProfilesService")
class FindAllCustomerProfilesServiceTest {

    @Mock
    private CustomerProfileRepositoryPort customerProfileRepositoryPort;

    @InjectMocks
    private FindAllCustomerProfilesService findAllCustomerProfilesService;

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findAll - hay perfiles activos - retorna el flujo con los perfiles")
            void findAll_activeProfilesExist_returnsFlowWithProfiles() {
                // Arrange
                CustomerProfile vip = CustomerProfileMother.activeVipProfile();
                CustomerProfile pyme = CustomerProfileMother.activePymeProfile();
                when(customerProfileRepositoryPort.findAllActive()).thenReturn(Flowable.just(vip, pyme));

                // Act
                TestSubscriber<CustomerProfile> testSubscriber = findAllCustomerProfilesService.findAll().test();

                // Assert
                testSubscriber.assertComplete();
                testSubscriber.assertValueCount(2);
            }
        }

        @Nested
        @Tag("rare-case")
        @DisplayName("Casos poco frecuentes")
        class RareCases {

            @Test
            @DisplayName("findAll - no hay perfiles activos - retorna un flujo vacio sin error")
            void findAll_noActiveProfiles_returnsEmptyFlowWithoutError() {
                // Arrange
                when(customerProfileRepositoryPort.findAllActive()).thenReturn(Flowable.empty());

                // Act
                TestSubscriber<CustomerProfile> testSubscriber = findAllCustomerProfilesService.findAll().test();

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
                when(customerProfileRepositoryPort.findAllActive()).thenReturn(Flowable.error(databaseError));

                // Act
                TestSubscriber<CustomerProfile> testSubscriber = findAllCustomerProfilesService.findAll().test();

                // Assert
                testSubscriber.assertError(databaseError);
            }
        }
    }
}
