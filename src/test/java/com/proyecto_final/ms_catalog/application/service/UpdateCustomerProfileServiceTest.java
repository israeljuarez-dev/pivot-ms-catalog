package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateCustomerProfileDto;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindCustomerProfileByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.application.validator.CustomerProfileRulesValidator;
import com.proyecto_final.ms_catalog.domain.exception.CustomerProfileNotFoundException;
import com.proyecto_final.ms_catalog.domain.exception.InvalidCustomerProfileConditionsException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import com.proyecto_final.ms_catalog.support.CustomerProfileMother;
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
@DisplayName("UpdateCustomerProfileService")
class UpdateCustomerProfileServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-02-01T10:00:00Z");

    @Mock
    private FindCustomerProfileByIdUseCase findCustomerProfileByIdUseCase;

    @Mock
    private CustomerProfileRepositoryPort customerProfileRepositoryPort;

    private UpdateCustomerProfileService updateCustomerProfileService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        updateCustomerProfileService = new UpdateCustomerProfileService(
                findCustomerProfileByIdUseCase,
                customerProfileRepositoryPort,
                new CustomerProfileRulesValidator(),
                clock);
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("update - condiciones validas para el perfil - actualiza el perfil")
            void update_validConditionsForProfile_updatesProfile() {
                // Arrange
                CustomerProfile existing = CustomerProfileMother.activeVipProfile();
                UpdateCustomerProfileDto dto = CustomerProfileMother.updateVipDto(existing.getId());
                when(findCustomerProfileByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(customerProfileRepositoryPort.save(any(CustomerProfile.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<CustomerProfile> testObserver = updateCustomerProfileService.update(dto).test();

                // Assert
                testObserver.assertComplete();
                CustomerProfile result = testObserver.values().get(0);
                assertNotNull(result);
                assertEquals(new BigDecimal("2500.00"), result.getMinimumDailyAverageBalance());
                assertEquals(FIXED_INSTANT, result.getUpdatedAt());
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("update - el perfil no existe - propaga CustomerProfileNotFoundException sin guardar")
            void update_profileNotFound_propagatesNotFoundWithoutSaving() {
                // Arrange
                UpdateCustomerProfileDto dto =
                        CustomerProfileMother.updateVipDto(CustomerProfileMother.VALID_PROFILE_ID);
                when(findCustomerProfileByIdUseCase.findById(dto.profileId()))
                        .thenReturn(Single.error(
                                new CustomerProfileNotFoundException(dto.profileId())));

                // Act
                TestObserver<CustomerProfile> testObserver = updateCustomerProfileService.update(dto).test();

                // Assert
                testObserver.assertError(CustomerProfileNotFoundException.class);
                verify(customerProfileRepositoryPort, never()).save(any());
            }

            @Test
            @DisplayName("update - condiciones nuevas no corresponden al codigo del perfil - "
                    + "lanza InvalidCustomerProfileConditionsException sin guardar")
            void update_conditionsDoNotMatchProfileCode_throwsInvalidConditionsWithoutSaving() {
                // Arrange
                CustomerProfile existing = CustomerProfileMother.activeVipProfile();
                UpdateCustomerProfileDto dto = UpdateCustomerProfileDto.builder()
                        .profileId(existing.getId())
                        .isCreditCardRequired(false)
                        .minimumDailyAverageBalance(null)
                        .isMaintenanceFeeExempt(false)
                        .description("invalid")
                        .build();
                when(findCustomerProfileByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));

                // Act
                TestObserver<CustomerProfile> testObserver = updateCustomerProfileService.update(dto).test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof InvalidCustomerProfileConditionsException
                                && ((InvalidCustomerProfileConditionsException) error).getCode()
                                == ProfileCodeEnum.VIP
                );
                verify(customerProfileRepositoryPort, never()).save(any());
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
                CustomerProfile existing = CustomerProfileMother.activeVipProfile();
                UpdateCustomerProfileDto dto = CustomerProfileMother.updateVipDto(existing.getId());
                RuntimeException databaseError = new RuntimeException("Mongo write timeout");
                when(findCustomerProfileByIdUseCase.findById(existing.getId())).thenReturn(Single.just(existing));
                when(customerProfileRepositoryPort.save(any(CustomerProfile.class)))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<CustomerProfile> testObserver = updateCustomerProfileService.update(dto).test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}
