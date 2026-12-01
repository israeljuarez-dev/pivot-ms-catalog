package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.validation.CatalogValidationConstants;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CreateCustomerProfileRequestDto(

        @NotNull(message = "code is required")
        ProfileCodeEnum code,

        @NotNull(message = "customerType is required")
        CustomerTypeEnum customerType,

        boolean isCreditCardRequired,

        @Positive(message = "minimumDailyAverageBalance must be greater than zero")
        @Digits(
                integer = CatalogValidationConstants.AMOUNT_INTEGER_DIGITS,
                fraction = CatalogValidationConstants.AMOUNT_FRACTION_DIGITS,
                message = "minimumDailyAverageBalance must have at most 12 integer digits and 2 decimals"
        )
        BigDecimal minimumDailyAverageBalance,

        boolean isMaintenanceFeeExempt,

        @NotBlank(message = "description is required")
        @Size(max = CatalogValidationConstants.DESCRIPTION_MAX_LENGTH,
                message = "description must have at most 200 characters")
        String description) {
}
