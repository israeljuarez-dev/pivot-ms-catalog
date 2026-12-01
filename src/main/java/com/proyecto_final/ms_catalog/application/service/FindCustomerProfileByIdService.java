package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindCustomerProfileByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.CustomerProfileNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class FindCustomerProfileByIdService implements FindCustomerProfileByIdUseCase {

    private final CustomerProfileRepositoryPort customerProfileRepositoryPort;

    @Override
    public Single<CustomerProfile> findById(String profileId) {
        return customerProfileRepositoryPort.findActiveById(profileId)
                .switchIfEmpty(Single.defer(() -> {
                    log.warn("Customer profile not found, id {}", profileId);
                    return Single.error(new CustomerProfileNotFoundException(profileId));
                }));
    }
}
