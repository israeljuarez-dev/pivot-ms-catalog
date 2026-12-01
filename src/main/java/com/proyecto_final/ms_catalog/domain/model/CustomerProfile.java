package com.proyecto_final.ms_catalog.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * Perfil de cliente (dato maestro). Modelo de dominio inmutable: cualquier cambio
 * produce una nueva instancia mediante {@link #toBuilder()}.
 */
@Getter
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomerProfile {

    @EqualsAndHashCode.Include
    private final String id;

    private final ProfileCodeEnum code;

    private final CustomerTypeEnum customerType;

    // Condición propia del perfil VIP y PYME: exige tarjeta de crédito previa con el banco
    private final boolean isCreditCardRequired;

    // Condición propia del perfil VIP (cuenta de ahorro)
    private final BigDecimal minimumDailyAverageBalance;

    // Condición propia del perfil PYME (cuenta corriente)
    private final boolean isMaintenanceFeeExempt;

    private final String description;

    // Soft delete: un perfil eliminado se conserva con isActive = false
    private final boolean isActive;

    private final Instant createdAt;

    private final Instant updatedAt;

    /**
     * Devuelve una copia del perfil con las condiciones y la descripción actualizadas.
     * El código y el tipo de cliente no se modifican porque forman su identidad.
     *
     * @param isCreditCardRequired        nueva exigencia de tarjeta de crédito
     * @param minimumDailyAverageBalance  nuevo promedio diario mínimo mensual
     * @param isMaintenanceFeeExempt      nueva exoneración de comisión de mantenimiento
     * @param description                 nueva descripción
     * @param now                         instante de la actualización
     * @return copia actualizada del perfil
     */
    public CustomerProfile update(
            boolean isCreditCardRequired,
            BigDecimal minimumDailyAverageBalance,
            boolean isMaintenanceFeeExempt,
            String description,
            Instant now) {
        return toBuilder()
                .isCreditCardRequired(isCreditCardRequired)
                .minimumDailyAverageBalance(minimumDailyAverageBalance)
                .isMaintenanceFeeExempt(isMaintenanceFeeExempt)
                .description(description)
                .updatedAt(now)
                .build();
    }

    /**
     * Devuelve una copia del perfil marcada como inactiva (eliminación lógica).
     *
     * @param now instante de la eliminación
     * @return copia inactiva del perfil
     */
    public CustomerProfile deactivate(Instant now) {
        return toBuilder()
                .isActive(false)
                .updatedAt(now)
                .build();
    }
}