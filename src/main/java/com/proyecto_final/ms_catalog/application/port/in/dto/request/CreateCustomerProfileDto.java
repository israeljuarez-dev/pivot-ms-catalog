package com.proyecto_final.ms_catalog.application.port.in.dto.request;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CreateCustomerProfileDto(
        ProfileCodeEnum code,
        CustomerTypeEnum customerType,
        boolean isCreditCardRequired,
        BigDecimal minimumDailyAverageBalance,
        boolean isMaintenanceFeeExempt,
        String description) {
}
