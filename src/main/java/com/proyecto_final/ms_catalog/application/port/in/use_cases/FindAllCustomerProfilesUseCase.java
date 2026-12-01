package com.proyecto_final.ms_catalog.application.port.in.use_cases;

import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import io.reactivex.rxjava3.core.Flowable;

public interface FindAllCustomerProfilesUseCase {
    Flowable<CustomerProfile> findAll();
}
