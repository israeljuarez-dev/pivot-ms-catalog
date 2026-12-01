package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.controller;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.*;
import com.proyecto_final.ms_catalog.domain.exception.AccountTypeParameterNotFoundException;
import com.proyecto_final.ms_catalog.domain.exception.DuplicateAccountTypeParameterException;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.CreateAccountTypeParameterRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response.AccountTypeParameterResponseDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.exception.GlobalExceptionHandler;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.mapper.AccountTypeParameterRestMapper;
import com.proyecto_final.ms_catalog.support.AccountTypeParameterMother;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.jspecify.annotations.NonNull;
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
@DisplayName("AccountTypeParameterController")
class AccountTypeParameterControllerTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    @Mock
    private CreateAccountTypeParameterUseCase createAccountTypeParameterUseCase;

    @Mock
    private FindAllAccountTypeParametersUseCase findAllAccountTypeParametersUseCase;

    @Mock
    private FindAccountTypeParameterByIdUseCase findAccountTypeParameterByIdUseCase;

    @Mock
    private UpdateAccountTypeParameterUseCase updateAccountTypeParameterUseCase;

    @Mock
    private DeleteAccountTypeParameterUseCase deleteAccountTypeParameterUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        // AccountTypeParameterRestMapper es un colaborador simple y puro: se usa una instancia real, no un mock.
        AccountTypeParameterController accountTypeParameterController = getAccountTypeParameterController();
        Clock fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

        webTestClient = WebTestClient.bindToController(accountTypeParameterController)
                .controllerAdvice(new GlobalExceptionHandler(fixedClock))
                .build();
    }

    private @NonNull AccountTypeParameterController getAccountTypeParameterController() {
        AccountTypeParameterRestMapper accountTypeParameterRestMapper = new AccountTypeParameterRestMapper();
        return new AccountTypeParameterController(
                createAccountTypeParameterUseCase,
                findAllAccountTypeParametersUseCase,
                findAccountTypeParameterByIdUseCase,
                updateAccountTypeParameterUseCase,
                deleteAccountTypeParameterUseCase,
                accountTypeParameterRestMapper);
    }

    @Nested
    @DisplayName("POST /account-type-parameters")
    class Create {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("create - monto minimo de apertura en cero - retorna 201 con el parametro creado")
            void create_zeroMinimumOpeningAmount_returns201WithCreatedParameter() {
                // Arrange
                CreateAccountTypeParameterRequestDto request = CreateAccountTypeParameterRequestDto.builder()
                        .accountType(AccountTypeEnum.SAVINGS)
                        .minimumOpeningAmount(BigDecimal.ZERO)
                        .freeMonthlyTransactionLimit(5)
                        .extraTransactionFee(new BigDecimal("3.50"))
                        .build();
                AccountTypeParameter created = AccountTypeParameterMother.activeSavingsParameter();
                when(createAccountTypeParameterUseCase.create(any())).thenReturn(Single.just(created));

                // Act + Assert
                webTestClient.post().uri("/account-type-parameters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isCreated()
                        .expectBody(AccountTypeParameterResponseDto.class)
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
            @DisplayName("create - monto minimo de apertura negativo - retorna 400")
            void create_negativeMinimumOpeningAmount_returns400() {
                // Arrange
                CreateAccountTypeParameterRequestDto request = CreateAccountTypeParameterRequestDto.builder()
                        .accountType(AccountTypeEnum.SAVINGS)
                        .minimumOpeningAmount(new BigDecimal("-10.00"))
                        .freeMonthlyTransactionLimit(5)
                        .extraTransactionFee(new BigDecimal("3.50"))
                        .build();

                // Act + Assert
                webTestClient.post().uri("/account-type-parameters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isBadRequest();
            }

            @Test
            @DisplayName("create - ya existe un parametro para el tipo de cuenta - retorna 409")
            void create_duplicateParameter_returns409() {
                // Arrange
                CreateAccountTypeParameterRequestDto request = CreateAccountTypeParameterRequestDto.builder()
                        .accountType(AccountTypeEnum.SAVINGS)
                        .minimumOpeningAmount(BigDecimal.ZERO)
                        .freeMonthlyTransactionLimit(5)
                        .extraTransactionFee(new BigDecimal("3.50"))
                        .build();
                when(createAccountTypeParameterUseCase.create(any()))
                        .thenReturn(Single.error(new DuplicateAccountTypeParameterException(AccountTypeEnum.SAVINGS)));

                // Act + Assert
                webTestClient.post().uri("/account-type-parameters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isEqualTo(409);
            }
        }
    }

    @Nested
    @DisplayName("GET /account-type-parameters/{parameterId}")
    class FindById {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findById - parametro existente - retorna 200 con el parametro")
            void findById_existingParameter_returns200WithParameter() {
                // Arrange
                AccountTypeParameter parameter = AccountTypeParameterMother.activeSavingsParameter();
                when(findAccountTypeParameterByIdUseCase.findById(parameter.getId()))
                        .thenReturn(Single.just(parameter));

                // Act + Assert
                webTestClient.get().uri("/account-type-parameters/{parameterId}", parameter.getId())
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(AccountTypeParameterResponseDto.class)
                        .value(response -> {
                            assert response != null;
                            assertEquals(parameter.getId(), response.id());
                        });
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("findById - parametro inexistente - retorna 404")
            void findById_missingParameter_returns404() {
                // Arrange
                when(findAccountTypeParameterByIdUseCase.findById("missing-id"))
                        .thenReturn(Single.error(new AccountTypeParameterNotFoundException("missing-id")));

                // Act + Assert
                webTestClient.get().uri("/account-type-parameters/{parameterId}", "missing-id")
                        .exchange()
                        .expectStatus().isNotFound();
            }
        }
    }
}
