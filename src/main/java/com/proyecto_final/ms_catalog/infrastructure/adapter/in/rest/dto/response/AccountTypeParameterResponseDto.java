package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import lombok.Builder;

@Builder
public record AccountTypeParameterResponseDto(
        String id,
        AccountTypeEnum accountType,
        BigDecimal minimumOpeningAmount,
        Integer freeMonthlyTransactionLimit,
        BigDecimal extraTransactionFee,
        Instant createdAt,
        Instant updatedAt) {
}
