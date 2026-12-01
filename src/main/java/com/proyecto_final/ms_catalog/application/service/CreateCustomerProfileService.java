package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateCustomerProfileDto;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.CreateCustomerProfileUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.application.validator.CustomerProfileRulesValidator;
import com.proyecto_final.ms_catalog.domain.exception.DuplicateCustomerProfileException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import io.reactivex.rxjava3.core.Single;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreateCustomerProfileService implements CreateCustomerProfileUseCase {

    private final CustomerProfileRepositoryPort customerProfileRepositoryPort;
    private final CustomerProfileRulesValidator customerProfileRulesValidator;
    private final Clock clock;

    @Override
    public Single<CustomerProfile> create(CreateCustomerProfileDto createCustomerProfileDto) {
        return Single.fromCallable(() -> validate(createCustomerProfileDto))
                .flatMap(validDto -> customerProfileRepositoryPort
                        .existsActiveByCodeAndCustomerType(validDto.code(), validDto.customerType())
                        .flatMap(alreadyExists -> saveIfNotDuplicated(validDto, alreadyExists)));
    }

    private CreateCustomerProfileDto validate(CreateCustomerProfileDto createCustomerProfileDto) {
        customerProfileRulesValidator.validateAllowedForCustomerType(
                createCustomerProfileDto.code(), createCustomerProfileDto.customerType());
        customerProfileRulesValidator.validateConditions(
                createCustomerProfileDto.code(),
                createCustomerProfileDto.isCreditCardRequired(),
                createCustomerProfileDto.minimumDailyAverageBalance(),
                createCustomerProfileDto.isMaintenanceFeeExempt());
        return createCustomerProfileDto;
    }

    private Single<CustomerProfile> saveIfNotDuplicated(
            CreateCustomerProfileDto createCustomerProfileDto, boolean alreadyExists) {
        if (alreadyExists) {
            log.warn("Profile rejected, {} already active for customer type {}",
                    createCustomerProfileDto.code(), createCustomerProfileDto.customerType());
            return Single.error(new DuplicateCustomerProfileException(
                    createCustomerProfileDto.code(), createCustomerProfileDto.customerType()));
        }
        return customerProfileRepositoryPort.save(buildNewProfile(createCustomerProfileDto));
    }

    private CustomerProfile buildNewProfile(CreateCustomerProfileDto createCustomerProfileDto) {
        Instant now = clock.instant();
        return CustomerProfile.builder()
                .code(createCustomerProfileDto.code())
                .customerType(createCustomerProfileDto.customerType())
                .isCreditCardRequired(createCustomerProfileDto.isCreditCardRequired())
                .minimumDailyAverageBalance(createCustomerProfileDto.minimumDailyAverageBalance())
                .isMaintenanceFeeExempt(createCustomerProfileDto.isMaintenanceFeeExempt())
                .description(createCustomerProfileDto.description())
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
}
