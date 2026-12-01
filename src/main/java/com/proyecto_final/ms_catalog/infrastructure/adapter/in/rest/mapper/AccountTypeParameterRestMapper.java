package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.mapper;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.CreateAccountTypeParameterRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.UpdateAccountTypeParameterRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response.AccountTypeParameterResponseDto;
import org.springframework.stereotype.Component;

@Component
public class AccountTypeParameterRestMapper {

    public CreateAccountTypeParameterDto toCreateDto(CreateAccountTypeParameterRequestDto request) {
        return CreateAccountTypeParameterDto.builder()
                .accountType(request.accountType())
                .minimumOpeningAmount(request.minimumOpeningAmount())
                .freeMonthlyTransactionLimit(request.freeMonthlyTransactionLimit())
                .extraTransactionFee(request.extraTransactionFee())
                .build();
    }

    public UpdateAccountTypeParameterDto toUpdateDto(
            String parameterId, UpdateAccountTypeParameterRequestDto request) {
        return UpdateAccountTypeParameterDto.builder()
                .parameterId(parameterId)
                .minimumOpeningAmount(request.minimumOpeningAmount())
                .freeMonthlyTransactionLimit(request.freeMonthlyTransactionLimit())
                .extraTransactionFee(request.extraTransactionFee())
                .build();
    }

    public AccountTypeParameterResponseDto toResponse(AccountTypeParameter accountTypeParameter) {
        return AccountTypeParameterResponseDto.builder()
                .id(accountTypeParameter.getId())
                .accountType(accountTypeParameter.getAccountType())
                .minimumOpeningAmount(accountTypeParameter.getMinimumOpeningAmount())
                .freeMonthlyTransactionLimit(accountTypeParameter.getFreeMonthlyTransactionLimit())
                .extraTransactionFee(accountTypeParameter.getExtraTransactionFee())
                .createdAt(accountTypeParameter.getCreatedAt())
                .updatedAt(accountTypeParameter.getUpdatedAt())
                .build();
    }
}
