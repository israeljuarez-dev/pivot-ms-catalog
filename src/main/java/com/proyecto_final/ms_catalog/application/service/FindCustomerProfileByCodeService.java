package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindCustomerProfileByCodeUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.CustomerProfileNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class FindCustomerProfileByCodeService implements FindCustomerProfileByCodeUseCase {

    private final CustomerProfileRepositoryPort customerProfileRepositoryPort;

    @Override
    public Single<CustomerProfile> findByCodeAndCustomerType(ProfileCodeEnum code, CustomerTypeEnum customerType) {
        return customerProfileRepositoryPort.findActiveByCodeAndCustomerType(code, customerType)
                .switchIfEmpty(Single.defer(() -> {
                    log.warn("Customer profile not configured for code {} and customer type {}", code, customerType);
                    return Single.error(new CustomerProfileNotFoundException(code, customerType));
                }));
    }
}
