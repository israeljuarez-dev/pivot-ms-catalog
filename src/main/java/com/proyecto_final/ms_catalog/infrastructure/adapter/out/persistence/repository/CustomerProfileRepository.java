package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity.CustomerProfileEntity;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;

public interface CustomerProfileRepository extends RxJava3CrudRepository<CustomerProfileEntity, String> {

    Maybe<CustomerProfileEntity> findByIdAndIsActiveTrue(String id);

    Flowable<CustomerProfileEntity> findByIsActiveTrue();

    Single<Boolean> existsByCodeAndCustomerTypeAndIsActiveTrue(ProfileCodeEnum code, CustomerTypeEnum customerType);

    Maybe<CustomerProfileEntity> findByCodeAndCustomerTypeAndIsActiveTrue(
            ProfileCodeEnum code, CustomerTypeEnum customerType);
}
