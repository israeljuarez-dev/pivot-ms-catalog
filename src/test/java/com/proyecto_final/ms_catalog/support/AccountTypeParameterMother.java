package com.proyecto_final.ms_catalog.support;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateAccountTypeParameterDto;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;

import java.math.BigDecimal;
import java.time.Instant;

public final class AccountTypeParameterMother {

    public static final String VALID_PARAMETER_ID = "parameter-001";
    public static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    private AccountTypeParameterMother() {
    }

    public static AccountTypeParameter activeSavingsParameter() {
        return AccountTypeParameter.builder()
                .id(VALID_PARAMETER_ID)
                .accountType(AccountTypeEnum.SAVINGS)
                .minimumOpeningAmount(BigDecimal.ZERO)
                .freeMonthlyTransactionLimit(5)
                .extraTransactionFee(new BigDecimal("3.50"))
                .isActive(true)
                .createdAt(FIXED_INSTANT)
                .updatedAt(FIXED_INSTANT)
                .build();
    }

    public static CreateAccountTypeParameterDto createSavingsDto() {
        return CreateAccountTypeParameterDto.builder()
                .accountType(AccountTypeEnum.SAVINGS)
                .minimumOpeningAmount(BigDecimal.ZERO)
                .freeMonthlyTransactionLimit(5)
                .extraTransactionFee(new BigDecimal("3.50"))
                .build();
    }

    public static UpdateAccountTypeParameterDto updateSavingsDto(String parameterId) {
        return UpdateAccountTypeParameterDto.builder()
                .parameterId(parameterId)
                .minimumOpeningAmount(new BigDecimal("50.00"))
                .freeMonthlyTransactionLimit(8)
                .extraTransactionFee(new BigDecimal("4.00"))
                .build();
    }
}
