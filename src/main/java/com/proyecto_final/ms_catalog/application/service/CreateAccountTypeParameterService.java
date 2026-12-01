package com.proyecto_final.ms_catalog.application.service;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.application.port.in.use_cases.CreateAccountTypeParameterUseCase;
import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.exception.DuplicateAccountTypeParameterException;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import io.reactivex.rxjava3.core.Single;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreateAccountTypeParameterService implements CreateAccountTypeParameterUseCase {

    private final AccountTypeParameterRepositoryPort accountTypeParameterRepositoryPort;
    private final Clock clock;

    @Override
    public Single<AccountTypeParameter> create(CreateAccountTypeParameterDto createAccountTypeParameterDto) {
        return accountTypeParameterRepositoryPort
                .existsActiveByAccountType(createAccountTypeParameterDto.accountType())
                .flatMap(alreadyExists -> saveIfNotDuplicated(createAccountTypeParameterDto, alreadyExists));
    }

    private Single<AccountTypeParameter> saveIfNotDuplicated(
            CreateAccountTypeParameterDto createAccountTypeParameterDto, boolean alreadyExists) {
        if (alreadyExists) {
            log.warn("Account type parameter rejected, {} already has an active parameter",
                    createAccountTypeParameterDto.accountType());
            return Single.error(
                    new DuplicateAccountTypeParameterException(createAccountTypeParameterDto.accountType()));
        }
        return accountTypeParameterRepositoryPort.save(buildNewParameter(createAccountTypeParameterDto));
    }

    private AccountTypeParameter buildNewParameter(CreateAccountTypeParameterDto createAccountTypeParameterDto) {
        Instant now = clock.instant();
        return AccountTypeParameter.builder()
                .accountType(createAccountTypeParameterDto.accountType())
                .minimumOpeningAmount(createAccountTypeParameterDto.minimumOpeningAmount())
                .freeMonthlyTransactionLimit(createAccountTypeParameterDto.freeMonthlyTransactionLimit())
                .extraTransactionFee(createAccountTypeParameterDto.extraTransactionFee())
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
}
