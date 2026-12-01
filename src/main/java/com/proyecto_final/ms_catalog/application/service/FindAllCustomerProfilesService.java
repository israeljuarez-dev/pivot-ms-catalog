package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindAllCustomerProfilesUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import io.reactivex.rxjava3.core.Flowable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindAllCustomerProfilesService implements FindAllCustomerProfilesUseCase {

    private final CustomerProfileRepositoryPort customerProfileRepositoryPort;

    @Override
    public Flowable<CustomerProfile> findAll() {
        return customerProfileRepositoryPort.findAllActive();
    }
}
