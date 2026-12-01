package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateCustomerProfileDto;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindCustomerProfileByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.UpdateCustomerProfileUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.application.validator.CustomerProfileRulesValidator;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import io.reactivex.rxjava3.core.Single;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateCustomerProfileService implements UpdateCustomerProfileUseCase {

    private final FindCustomerProfileByIdUseCase findCustomerProfileByIdUseCase;
    private final CustomerProfileRepositoryPort customerProfileRepositoryPort;
    private final CustomerProfileRulesValidator customerProfileRulesValidator;
    private final Clock clock;

    @Override
    public Single<CustomerProfile> update(UpdateCustomerProfileDto updateCustomerProfileDto) {
        return findCustomerProfileByIdUseCase.findById(updateCustomerProfileDto.profileId())
                .map(profile -> applyUpdate(profile, updateCustomerProfileDto))
                .flatMap(customerProfileRepositoryPort::save);
    }

    private CustomerProfile applyUpdate(CustomerProfile profile, UpdateCustomerProfileDto updateCustomerProfileDto) {
        customerProfileRulesValidator.validateConditions(
                profile.getCode(),
                updateCustomerProfileDto.isCreditCardRequired(),
                updateCustomerProfileDto.minimumDailyAverageBalance(),
                updateCustomerProfileDto.isMaintenanceFeeExempt());

        return profile.update(
                updateCustomerProfileDto.isCreditCardRequired(),
                updateCustomerProfileDto.minimumDailyAverageBalance(),
                updateCustomerProfileDto.isMaintenanceFeeExempt(),
                updateCustomerProfileDto.description(),
                clock.instant());
    }
}