package com.proyecto_final.ms_catalog.application.port.out;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

public interface AccountTypeParameterRepositoryPort {

    Single<AccountTypeParameter> save(AccountTypeParameter accountTypeParameter);

    Maybe<AccountTypeParameter> findActiveById(String parameterId);

    Flowable<AccountTypeParameter> findAllActive();

    Single<Boolean> existsActiveByAccountType(AccountTypeEnum accountType);
}
