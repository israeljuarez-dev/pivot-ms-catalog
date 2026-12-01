package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateCustomerProfileDto;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.application.validator.CustomerProfileRulesValidator;
import com.proyecto_final.ms_catalog.domain.exception.DuplicateCustomerProfileException;
import com.proyecto_final.ms_catalog.domain.exception.InvalidCustomerProfileConditionsException;
import com.proyecto_final.ms_catalog.domain.exception.ProfileNotAllowedForCustomerTypeException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * CustomerProfileRulesValidator es un colaborador simple y puro (sin dependencias ni I/O):
 * se usa una instancia real para ejercer sus ramas, no un mock.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateCustomerProfileService")
class CreateCustomerProfileServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    @Mock
    private CustomerProfileRepositoryPort customerProfileRepositoryPort;

    private CreateCustomerProfileService createCustomerProfileService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        createCustomerProfileService = new CreateCustomerProfileService(
                customerProfileRepositoryPort, new CustomerProfileRulesValidator(), clock);
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("create - perfil VIP valido sin duplicado - crea el perfil")
            void create_validVipProfileWithNoDuplicate_createsProfile() {
                // Arrange
                CreateCustomerProfileDto dto = CustomerProfileMother.createVipDto();
                when(customerProfileRepositoryPort
                        .existsActiveByCodeAndCustomerType(dto.code(), dto.customerType()))
                        .thenReturn(Single.just(false));
                when(customerProfileRepositoryPort.save(any(CustomerProfile.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<CustomerProfile> testObserver = createCustomerProfileService.create(dto).test();

                // Assert
                testObserver.assertComplete();
                testObserver.assertNoErrors();
                CustomerProfile saved = testObserver.values().get(0);
                assertNotNull(saved);
                assertAll(
                        () -> assertEquals(ProfileCodeEnum.VIP, saved.getCode()),
                        () -> assertEquals(CustomerTypeEnum.PERSONAL, saved.getCustomerType()),
                        () -> assertTrue(saved.isCreditCardRequired()),
                        () -> assertEquals(new BigDecimal("2000.00"), saved.getMinimumDailyAverageBalance()),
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
            @DisplayName("create - perfil PYME valido sin duplicado - crea el perfil")
            void create_validPymeProfileWithNoDuplicate_createsProfile() {
                // Arrange
                CreateCustomerProfileDto dto = CustomerProfileMother.createPymeDto();
                when(customerProfileRepositoryPort
                        .existsActiveByCodeAndCustomerType(dto.code(), dto.customerType()))
                        .thenReturn(Single.just(false));
                when(customerProfileRepositoryPort.save(any(CustomerProfile.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<CustomerProfile> testObserver = createCustomerProfileService.create(dto).test();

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
            @DisplayName("create - VIP para cliente empresarial - lanza ProfileNotAllowedForCustomerTypeException "
                    + "sin consultar el repositorio")
            void create_vipForBusinessCustomer_throwsProfileNotAllowedWithoutQueryingRepository() {
                // Arrange
                CreateCustomerProfileDto dto = CreateCustomerProfileDto.builder()
                        .code(ProfileCodeEnum.VIP)
                        .customerType(CustomerTypeEnum.BUSINESS)
                        .isCreditCardRequired(true)
                        .minimumDailyAverageBalance(new BigDecimal("2000.00"))
                        .isMaintenanceFeeExempt(false)
                        .description("invalid")
                        .build();

                // Act
                TestObserver<CustomerProfile> testObserver = createCustomerProfileService.create(dto).test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof ProfileNotAllowedForCustomerTypeException
                                && ((ProfileNotAllowedForCustomerTypeException) error).getCode() == ProfileCodeEnum.VIP
                );
                verify(customerProfileRepositoryPort, never())
                        .existsActiveByCodeAndCustomerType(any(), any());
                verify(customerProfileRepositoryPort, never()).save(any());
            }

            @Test
            @DisplayName("create - VIP sin promedio diario minimo - lanza InvalidCustomerProfileConditionsException")
            void create_vipWithoutMinimumBalance_throwsInvalidConditions() {
                // Arrange
                CreateCustomerProfileDto dto = CreateCustomerProfileDto.builder()
                        .code(ProfileCodeEnum.VIP)
                        .customerType(CustomerTypeEnum.PERSONAL)
                        .isCreditCardRequired(true)
                        .minimumDailyAverageBalance(null)
                        .isMaintenanceFeeExempt(false)
                        .description("invalid")
                        .build();

                // Act
                TestObserver<CustomerProfile> testObserver = createCustomerProfileService.create(dto).test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof InvalidCustomerProfileConditionsException
                                && ((InvalidCustomerProfileConditionsException) error).getCode()
                                == ProfileCodeEnum.VIP
                );
                verify(customerProfileRepositoryPort, never()).save(any());
            }

            @Test
            @DisplayName("create - ya existe un perfil activo con el mismo codigo y tipo de cliente - "
                    + "lanza DuplicateCustomerProfileException sin guardar")
            void create_duplicateActiveProfile_throwsDuplicateWithoutSaving() {
                // Arrange
                CreateCustomerProfileDto dto = CustomerProfileMother.createVipDto();
                when(customerProfileRepositoryPort
                        .existsActiveByCodeAndCustomerType(dto.code(), dto.customerType()))
                        .thenReturn(Single.just(true));

                // Act
                TestObserver<CustomerProfile> testObserver = createCustomerProfileService.create(dto).test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof DuplicateCustomerProfileException
                                && ((DuplicateCustomerProfileException) error).getCode() == ProfileCodeEnum.VIP
                );
                verify(customerProfileRepositoryPort, never()).save(any());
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
                CreateCustomerProfileDto dto = CustomerProfileMother.createVipDto();
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(customerProfileRepositoryPort
                        .existsActiveByCodeAndCustomerType(dto.code(), dto.customerType()))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<CustomerProfile> testObserver = createCustomerProfileService.create(dto).test();

                // Assert
                testObserver.assertError(databaseError);
                verify(customerProfileRepositoryPort, never()).save(any());
            }

            @Test
            @DisplayName("create - el guardado falla con error no declarado - propaga el error")
            void create_saveFailsWithUnexpectedError_propagatesError() {
                // Arrange
                CreateCustomerProfileDto dto = CustomerProfileMother.createVipDto();
                RuntimeException databaseError = new RuntimeException("Mongo write timeout");
                when(customerProfileRepositoryPort
                        .existsActiveByCodeAndCustomerType(dto.code(), dto.customerType()))
                        .thenReturn(Single.just(false));
                when(customerProfileRepositoryPort.save(any(CustomerProfile.class)))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<CustomerProfile> testObserver = createCustomerProfileService.create(dto).test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}