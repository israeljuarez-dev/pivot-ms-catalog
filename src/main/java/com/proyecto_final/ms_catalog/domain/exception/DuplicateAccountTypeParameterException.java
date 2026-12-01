package com.proyecto_final.ms_catalog.domain.exception;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import lombok.Getter;

/**
 * Se lanza cuando ya existe un parámetro activo para el mismo tipo de cuenta.
 */
@Getter
public class DuplicateAccountTypeParameterException extends RuntimeException {

    private final AccountTypeEnum accountType;

    public DuplicateAccountTypeParameterException(AccountTypeEnum accountType) {
        super("An active parameter already exists for account type " + accountType);
        this.accountType = accountType;
    }
}
