package com.proyecto_final.ms_catalog.application.port.in.use_cases;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import io.reactivex.rxjava3.core.Single;

public interface UpdateAccountTypeParameterUseCase {
    Single<AccountTypeParameter> update(UpdateAccountTypeParameterDto updateAccountTypeParameterDto);
}
