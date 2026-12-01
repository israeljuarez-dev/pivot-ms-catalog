package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.validation.CatalogValidationConstants;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CreateAccountTypeParameterRequestDto(

        @NotNull(message = "accountType is required")
        AccountTypeEnum accountType,

        @NotNull(message = "minimumOpeningAmount is required")
        @PositiveOrZero(message = "minimumOpeningAmount must be zero or greater")
        @Digits(
                integer = CatalogValidationConstants.AMOUNT_INTEGER_DIGITS,
                fraction = CatalogValidationConstants.AMOUNT_FRACTION_DIGITS,
                message = "minimumOpeningAmount must have at most 12 integer digits and 2 decimals"
        )
        BigDecimal minimumOpeningAmount,

        @NotNull(message = "freeMonthlyTransactionLimit is required")
        @Min(value = 0, message = "freeMonthlyTransactionLimit must be zero or greater")
        Integer freeMonthlyTransactionLimit,

        @NotNull(message = "extraTransactionFee is required")
        @PositiveOrZero(message = "extraTransactionFee must be zero or greater")
        @Digits(
                integer = CatalogValidationConstants.AMOUNT_INTEGER_DIGITS,
                fraction = CatalogValidationConstants.AMOUNT_FRACTION_DIGITS,
                message = "extraTransactionFee must have at most 12 integer digits and 2 decimals"
        )
        BigDecimal extraTransactionFee) {
}