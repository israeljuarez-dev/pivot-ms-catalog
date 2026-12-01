package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity.AccountTypeParameterEntity;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;

public interface AccountTypeParameterRepository
        extends RxJava3CrudRepository<AccountTypeParameterEntity, String> {

    Maybe<AccountTypeParameterEntity> findByIdAndIsActiveTrue(String id);

    Flowable<AccountTypeParameterEntity> findByIsActiveTrue();

    Single<Boolean> existsByAccountTypeAndIsActiveTrue(AccountTypeEnum accountType);
}
