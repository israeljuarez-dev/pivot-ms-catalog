package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.DeleteAccountTypeParameterUseCase;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindAccountTypeParameterByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import io.reactivex.rxjava3.core.Completable;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteAccountTypeParameterService implements DeleteAccountTypeParameterUseCase {

    private final FindAccountTypeParameterByIdUseCase findAccountTypeParameterByIdUseCase;
    private final AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;
    private final Clock clock;

    @Override
    public Completable delete(String parameterId) {
        return findAccountTypeParameterByIdUseCase.findById(parameterId)
                .map(parameter -> parameter.deactivate(clock.instant()))
                .flatMap(accountTypeParameterRepositoryPort::save)
                .ignoreElement();
    }
}
