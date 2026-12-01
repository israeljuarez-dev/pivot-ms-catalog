package com.proyecto_final.ms_catalog.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * Parámetro de negocio de un tipo de cuenta (dato maestro). Modelo de dominio inmutable:
 * cualquier cambio produce una nueva instancia mediante {@link #toBuilder()}.
 */
@Getter
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AccountTypeParameter {

    @EqualsAndHashCode.Include
    private final String id;

    private final AccountTypeEnum accountType;

    // Monto mínimo de apertura de una cuenta de este tipo; puede ser cero
    private final BigDecimal minimumOpeningAmount;

    // Número máximo de depósitos y retiros al mes sin comisión
    private final Integer freeMonthlyTransactionLimit;

    // Comisión cobrada por cada transacción que supera el límite mensual sin costo
    private final BigDecimal extraTransactionFee;

    // Soft delete: un parámetro eliminado se conserva con isActive = false
    private final boolean isActive;

    private final Instant createdAt;

    private final Instant updatedAt;

    /**
     * Devuelve una copia del parámetro con sus valores actualizados.
     * El tipo de cuenta no se modifica porque forma su identidad.
     *
     * @param minimumOpeningAmount        nuevo monto mínimo de apertura
     * @param freeMonthlyTransactionLimit nuevo límite mensual de transacciones sin comisión
     * @param extraTransactionFee         nueva comisión por transacción excedente
     * @param now                         instante de la actualización
     * @return copia actualizada del parámetro
     */
    public AccountTypeParameter update(
            BigDecimal minimumOpeningAmount,
            Integer freeMonthlyTransactionLimit,
            BigDecimal extraTransactionFee,
            Instant now) {
        return toBuilder()
                .minimumOpeningAmount(minimumOpeningAmount)
                .freeMonthlyTransactionLimit(freeMonthlyTransactionLimit)
                .extraTransactionFee(extraTransactionFee)
                .updatedAt(now)
                .build();
    }

    /**
     * Devuelve una copia del parámetro marcada como inactiva (eliminación lógica).
     *
     * @param now instante de la eliminación
     * @return copia inactiva del parámetro
     */
    public AccountTypeParameter deactivate(Instant now) {
        return toBuilder()
                .isActive(false)
                .updatedAt(now)
                .build();
    }
}