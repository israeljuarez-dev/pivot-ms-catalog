package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.controller;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.*;
import com.proyecto_final.ms_catalog.domain.exception.CustomerProfileNotFoundException;
import com.proyecto_final.ms_catalog.domain.exception.DuplicateCustomerProfileException;
import com.proyecto_final.ms_catalog.domain.exception.InvalidCustomerProfileConditionsException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.CreateCustomerProfileRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response.CustomerProfileResponseDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.exception.GlobalExceptionHandler;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.mapper.CustomerProfileRestMapper;
import com.proyecto_final.ms_catalog.support.CustomerProfileMother;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerProfileController")
class CustomerProfileControllerTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    @Mock
    private CreateCustomerProfileUseCase createCustomerProfileUseCase;

    @Mock
    private FindAllCustomerProfilesUseCase findAllCustomerProfilesUseCase;

    @Mock
    private FindCustomerProfileByIdUseCase findCustomerProfileByIdUseCase;

    @Mock
    private UpdateCustomerProfileUseCase updateCustomerProfileUseCase;

    @Mock
    private DeleteCustomerProfileUseCase deleteCustomerProfileUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        CustomerProfileRestMapper customerProfileRestMapper = new CustomerProfileRestMapper();
        CustomerProfileController customerProfileController = new CustomerProfileController(
                createCustomerProfileUseCase,
                findAllCustomerProfilesUseCase,
                findCustomerProfileByIdUseCase,
                updateCustomerProfileUseCase,
                deleteCustomerProfileUseCase,
                customerProfileRestMapper);
        Clock fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

        webTestClient = WebTestClient.bindToController(customerProfileController)
                .controllerAdvice(new GlobalExceptionHandler(fixedClock))
                .build();
    }

    @Nested
    @DisplayName("POST /customer-profiles")
    class Create {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("create - solicitud valida - retorna 201 con el perfil creado")
            void create_validRequest_returns201WithCreatedProfile() {
                // Arrange
                CreateCustomerProfileRequestDto request = CreateCustomerProfileRequestDto.builder()
                        .code(ProfileCodeEnum.VIP)
                        .customerType(CustomerTypeEnum.PERSONAL)
                        .isCreditCardRequired(true)
                        .minimumDailyAverageBalance(new BigDecimal("2000.00"))
                        .isMaintenanceFeeExempt(false)
                        .description("VIP personal profile")
                        .build();
                CustomerProfile created = CustomerProfileMother.activeVipProfile();
                when(createCustomerProfileUseCase.create(any())).thenReturn(Single.just(created));

                // Act + Assert
                webTestClient.post().uri("/customer-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isCreated()
                        .expectBody(CustomerProfileResponseDto.class)
                        .value(response -> {
                            assert response != null;
                            assertEquals(created.getId(), response.id());
                        });
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("create - condiciones no corresponden al perfil - retorna 422")
            void create_conditionsDoNotMatchProfile_returns422() {
                // Arrange
                CreateCustomerProfileRequestDto request = CreateCustomerProfileRequestDto.builder()
                        .code(ProfileCodeEnum.VIP)
                        .customerType(CustomerTypeEnum.PERSONAL)
                        .isCreditCardRequired(false)
                        .minimumDailyAverageBalance(null)
                        .isMaintenanceFeeExempt(false)
                        .description("invalid")
                        .build();
                when(createCustomerProfileUseCase.create(any()))
                        .thenReturn(Single.error(new InvalidCustomerProfileConditionsException(ProfileCodeEnum.VIP)));

                // Act + Assert
                webTestClient.post().uri("/customer-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isEqualTo(422);
            }

            @Test
            @DisplayName("create - cuerpo sin campos requeridos - retorna 400")
            void create_missingRequiredFields_returns400() {
                // Arrange
                String invalidJsonBody = "{}";

                // Act + Assert
                webTestClient.post().uri("/customer-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(invalidJsonBody)
                        .exchange()
                        .expectStatus().isBadRequest();
            }

            @Test
            @DisplayName("create - perfil ya existe para ese tipo de cliente - retorna 409")
            void create_duplicateProfile_returns409() {
                // Arrange
                CreateCustomerProfileRequestDto request = CreateCustomerProfileRequestDto.builder()
                        .code(ProfileCodeEnum.VIP)
                        .customerType(CustomerTypeEnum.PERSONAL)
                        .isCreditCardRequired(true)
                        .minimumDailyAverageBalance(new BigDecimal("2000.00"))
                        .isMaintenanceFeeExempt(false)
                        .description("VIP personal profile")
                        .build();
                when(createCustomerProfileUseCase.create(any()))
                        .thenReturn(Single.error(new DuplicateCustomerProfileException(
                                ProfileCodeEnum.VIP, CustomerTypeEnum.PERSONAL)));

                // Act + Assert
                webTestClient.post().uri("/customer-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isEqualTo(409);
            }
        }
    }

    @Nested
    @DisplayName("GET /customer-profiles/{profileId}")
    class FindById {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findById - perfil existente - retorna 200 con el perfil")
            void findById_existingProfile_returns200WithProfile() {
                // Arrange
                CustomerProfile profile = CustomerProfileMother.activeVipProfile();
                when(findCustomerProfileByIdUseCase.findById(profile.getId())).thenReturn(Single.just(profile));

                // Act + Assert
                webTestClient.get().uri("/customer-profiles/{profileId}", profile.getId())
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(CustomerProfileResponseDto.class)
                        .value(response -> {
                            assert response != null;
                            assertEquals(profile.getId(), response.id());
                        });
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("findById - perfil inexistente - retorna 404")
            void findById_missingProfile_returns404() {
                // Arrange
                when(findCustomerProfileByIdUseCase.findById("missing-id"))
                        .thenReturn(Single.error(new CustomerProfileNotFoundException("missing-id")));

                // Act + Assert
                webTestClient.get().uri("/customer-profiles/{profileId}", "missing-id")
                        .exchange()
                        .expectStatus().isNotFound();
            }
        }
    }

    @Nested
    @DisplayName("DELETE /customer-profiles/{profileId}")
    class Delete {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("delete - perfil existente - retorna 204")
            void delete_existingProfile_returns204() {
                // Arrange
                when(deleteCustomerProfileUseCase.delete(CustomerProfileMother.VALID_PROFILE_ID))
                        .thenReturn(Completable.complete());

                // Act + Assert
                webTestClient.delete().uri("/customer-profiles/{profileId}", CustomerProfileMother.VALID_PROFILE_ID)
                        .exchange()
                        .expectStatus().isNoContent();
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("delete - perfil inexistente - retorna 404")
            void delete_missingProfile_returns404() {
                // Arrange
                when(deleteCustomerProfileUseCase.delete("missing-id"))
                        .thenReturn(Completable.error(
                                new CustomerProfileNotFoundException("missing-id")));

                // Act + Assert
                webTestClient.delete().uri("/customer-profiles/{profileId}", "missing-id")
                        .exchange()
                        .expectStatus().isNotFound();
            }
        }
    }
}
