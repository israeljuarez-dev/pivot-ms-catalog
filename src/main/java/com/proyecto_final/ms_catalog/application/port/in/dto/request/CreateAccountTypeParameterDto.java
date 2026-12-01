package com.proyecto_final.ms_catalog.application.port.in.dto.request;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CreateAccountTypeParameterDto(
        AccountTypeEnum accountType,
        BigDecimal minimumOpeningAmount,
        Integer freeMonthlyTransactionLimit,
        BigDecimal extraTransactionFee) {
}
