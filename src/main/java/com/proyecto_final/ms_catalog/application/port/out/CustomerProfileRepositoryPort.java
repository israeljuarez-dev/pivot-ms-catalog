package com.proyecto_final.ms_catalog.application.port.out;

import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

public interface CustomerProfileRepositoryPort {

    Single<CustomerProfile> save(CustomerProfile customerProfile);

    Maybe<CustomerProfile> findActiveById(String profileId);

    Flowable<CustomerProfile> findAllActive();

    Single<Boolean> existsActiveByCodeAndCustomerType(ProfileCodeEnum code, CustomerTypeEnum customerType);

    Maybe<CustomerProfile> findActiveByCodeAndCustomerType(ProfileCodeEnum code, CustomerTypeEnum customerType);
}