package com.proyecto_final.ms_catalog.application.port.in.dto.request;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record UpdateCustomerProfileDto(
        String profileId,
        boolean isCreditCardRequired,
        BigDecimal minimumDailyAverageBalance,
        boolean isMaintenanceFeeExempt,
        String description) {
}
