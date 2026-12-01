package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindAccountTypeParameterByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.AccountTypeParameterNotFoundException;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class FindAccountTypeParameterByIdService implements FindAccountTypeParameterByIdUseCase {

    private final AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;

    @Override
    public Single<AccountTypeParameter> findById(String parameterId) {
        return accountTypeParameterRepositoryPort.findActiveById(parameterId)
                .switchIfEmpty(Single.defer(() -> {
                    log.warn("Account type parameter not found, id {}", parameterId);
                    return Single.error(new AccountTypeParameterNotFoundException(parameterId));
                }));
    }
}
