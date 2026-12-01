package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.DeleteCustomerProfileUseCase;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindCustomerProfileByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import io.reactivex.rxjava3.core.Completable;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteCustomerProfileService implements DeleteCustomerProfileUseCase {

    private final FindCustomerProfileByIdUseCase findCustomerProfileByIdUseCase;
    private final CustomerProfileRepositoryPort customerProfileRepositoryPort;
    private final Clock clock;

    @Override
    public Completable delete(String profileId) {
        return findCustomerProfileByIdUseCase.findById(profileId)
                .map(profile -> profile.deactivate(clock.instant()))
                .flatMap(customerProfileRepositoryPort::save)
                .ignoreElement();
    }
}
