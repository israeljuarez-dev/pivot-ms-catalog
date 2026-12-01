package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindCustomerProfileByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.CustomerProfileNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.support.CustomerProfileMother;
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
@DisplayName("DeleteCustomerProfileService")
class DeleteCustomerProfileServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-03-01T10:00:00Z");

    @Mock
    private FindCustomerProfileByIdUseCase findCustomerProfileByIdUseCase;

    @Mock
    private CustomerProfileRepositoryPort customerProfileRepositoryPort;

    @Captor
    private ArgumentCaptor<CustomerProfile> profileCaptor;

    private DeleteCustomerProfileService deleteCustomerProfileService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        deleteCustomerProfileService = new DeleteCustomerProfileService(
                findCustomerProfileByIdUseCase, customerProfileRepositoryPort, clock);
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("delete - el perfil existe y esta activo - lo marca inactivo (soft delete)")
            void delete_existingActiveProfile_marksItInactive() {
                // Arrange
                CustomerProfile existing = CustomerProfileMother.activeVipProfile();
                when(findCustomerProfileByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(customerProfileRepositoryPort.save(any(CustomerProfile.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<Void> testObserver = deleteCustomerProfileService.delete(existing.getId()).test();

                // Assert
                testObserver.assertComplete();
                testObserver.assertNoErrors();
                verify(customerProfileRepositoryPort).save(profileCaptor.capture());
                CustomerProfile saved = profileCaptor.getValue();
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
            @DisplayName("delete - el perfil no existe - propaga CustomerProfileNotFoundException sin guardar")
            void delete_profileNotFound_propagatesNotFoundWithoutSaving() {
                // Arrange
                when(findCustomerProfileByIdUseCase.findById(CustomerProfileMother.VALID_PROFILE_ID))
                        .thenReturn(Single.error(
                                new CustomerProfileNotFoundException(CustomerProfileMother.VALID_PROFILE_ID)));

                // Act
                TestObserver<Void> testObserver = deleteCustomerProfileService
                        .delete(CustomerProfileMother.VALID_PROFILE_ID)
                        .test();

                // Assert
                testObserver.assertError(CustomerProfileNotFoundException.class);
                verify(customerProfileRepositoryPort, never()).save(any());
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
                CustomerProfile existing = CustomerProfileMother.activeVipProfile();
                RuntimeException databaseError = new RuntimeException("Mongo write timeout");
                when(findCustomerProfileByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(customerProfileRepositoryPort.save(any(CustomerProfile.class)))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<Void> testObserver = deleteCustomerProfileService.delete(existing.getId()).test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}