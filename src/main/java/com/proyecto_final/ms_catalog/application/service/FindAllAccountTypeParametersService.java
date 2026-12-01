package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindAllAccountTypeParametersUseCase;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import io.reactivex.rxjava3.core.Flowable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindAllAccountTypeParametersService implements FindAllAccountTypeParametersUseCase {

    private final AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;

    @Override
    public Flowable<AccountTypeParameter> findAll() {
        return accountTypeParameterRepositoryPort.findAllActive();
    }
}