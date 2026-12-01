package com.proyecto_final.ms_catalog.application.validator;

import java.math.BigDecimal;

import com.proyecto_final.ms_catalog.domain.exception.InvalidCustomerProfileConditionsException;
import com.proyecto_final.ms_catalog.domain.exception.ProfileNotAllowedForCustomerTypeException;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Aplica las reglas de negocio de los perfiles de cliente que comparten la creación y la actualización.
 */
@Slf4j
@Component
public class CustomerProfileRulesValidator {

    public void validateAllowedForCustomerType(ProfileCodeEnum code, CustomerTypeEnum customerType) {
        if (!code.isAllowedFor(customerType)) {
            log.warn("Profile rejected, {} not allowed for customer type {}", code, customerType);
            throw new ProfileNotAllowedForCustomerTypeException(code, customerType);
        }
    }

    public void validateConditions(
            ProfileCodeEnum code,
            boolean isCreditCardRequired,
            BigDecimal minimumDailyAverageBalance,
            boolean isMaintenanceFeeExempt) {
        if (!code.acceptsConditions(isCreditCardRequired, minimumDailyAverageBalance, isMaintenanceFeeExempt)) {
            log.warn("Profile rejected, conditions do not match profile {}", code);
            throw new InvalidCustomerProfileConditionsException(code);
        }
    }
}
