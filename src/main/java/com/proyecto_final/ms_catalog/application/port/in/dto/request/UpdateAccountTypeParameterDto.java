package com.proyecto_final.ms_catalog.application.port.in.dto.request;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record UpdateAccountTypeParameterDto(
        String parameterId,
        BigDecimal minimumOpeningAmount,
        Integer freeMonthlyTransactionLimit,
        BigDecimal extraTransactionFee) {
}
