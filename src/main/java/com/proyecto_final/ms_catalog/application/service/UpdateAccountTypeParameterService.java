package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.FindAccountTypeParameterByIdUseCase;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.UpdateAccountTypeParameterUseCase;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import io.reactivex.rxjava3.core.Single;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateAccountTypeParameterService implements UpdateAccountTypeParameterUseCase {

    private final FindAccountTypeParameterByIdUseCase findAccountTypeParameterByIdUseCase;
    private final AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;
    private final Clock clock;

    @Override
    public Single<AccountTypeParameter> update(UpdateAccountTypeParameterDto updateAccountTypeParameterDto) {
        return findAccountTypeParameterByIdUseCase.findById(updateAccountTypeParameterDto.parameterId())
                .map(parameter -> parameter.update(
                        updateAccountTypeParameterDto.minimumOpeningAmount(),
                        updateAccountTypeParameterDto.freeMonthlyTransactionLimit(),
                        updateAccountTypeParameterDto.extraTransactionFee(),
                        clock.instant()))
                .flatMap(accountTypeParameterRepositoryPort::save);
    }
}
