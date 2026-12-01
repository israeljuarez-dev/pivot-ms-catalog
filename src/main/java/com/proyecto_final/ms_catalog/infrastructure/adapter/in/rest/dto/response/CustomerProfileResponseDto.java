package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import lombok.Builder;

@Builder
public record CustomerProfileResponseDto(
        String id,
        ProfileCodeEnum code,
        CustomerTypeEnum customerType,
        boolean isCreditCardRequired,
        BigDecimal minimumDailyAverageBalance,
        boolean isMaintenanceFeeExempt,
        String description,
        Instant createdAt,
        Instant updatedAt) {
}