package com.proyecto_final.ms_catalog.domain.model;

import java.math.BigDecimal;
import java.util.Set;
import lombok.RequiredArgsConstructor;

/**
 * Perfiles de cliente que maneja el banco. Cada perfil define a qué tipo de cliente
 * aplica y qué condiciones propias exige.
 */
@RequiredArgsConstructor
public enum ProfileCodeEnum {

    STANDARD(Set.of(CustomerTypeEnum.PERSONAL, CustomerTypeEnum.BUSINESS)),
    VIP(Set.of(CustomerTypeEnum.PERSONAL)),
    PYME(Set.of(CustomerTypeEnum.BUSINESS));

    private final Set<CustomerTypeEnum> allowedCustomerTypes;

    /**
     * Indica si este perfil se ofrece al tipo de cliente indicado.
     *
     * @param customerType tipo de cliente
     * @return true si el cliente puede tener este perfil
     */
    public boolean isAllowedFor(CustomerTypeEnum customerType) {
        return allowedCustomerTypes.contains(customerType);
    }

    /**
     * Indica si las condiciones recibidas corresponden a este perfil:
     * - STANDARD: no exige tarjeta de crédito, ni promedio diario mínimo, ni exonera la comisión de mantenimiento.
     * - VIP: exige tarjeta de crédito y un promedio diario mínimo mensual (cuenta de ahorro);
     *   no exonera la comisión de mantenimiento.
     * - PYME: exige tarjeta de crédito y exonera la comisión de mantenimiento (cuenta corriente);
     *   no exige promedio diario mínimo.
     *
     * @param isCreditCardRequired    si el perfil exige tarjeta de crédito previa
     * @param minimumDailyAverageBalance promedio diario mínimo mensual exigido (solo VIP)
     * @param isMaintenanceFeeExempt  si el perfil exonera la comisión de mantenimiento (solo PYME)
     * @return true si las condiciones son coherentes con el perfil
     */
    public boolean acceptsConditions(
            boolean isCreditCardRequired,
            BigDecimal minimumDailyAverageBalance,
            boolean isMaintenanceFeeExempt) {
        return switch (this) {
            case STANDARD -> !isCreditCardRequired
                    && minimumDailyAverageBalance == null
                    && !isMaintenanceFeeExempt;
            case VIP -> isCreditCardRequired
                    && minimumDailyAverageBalance != null
                    && !isMaintenanceFeeExempt;
            case PYME -> isCreditCardRequired
                    && minimumDailyAverageBalance == null
                    && isMaintenanceFeeExempt;
        };
    }
}
