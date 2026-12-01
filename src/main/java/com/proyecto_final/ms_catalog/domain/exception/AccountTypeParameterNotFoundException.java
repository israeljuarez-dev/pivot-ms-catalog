package com.proyecto_final.ms_catalog.domain.exception;

import lombok.Getter;

/**
 * Se lanza cuando no existe un parámetro de cuenta activo con el identificador recibido.
 */
@Getter
public class AccountTypeParameterNotFoundException extends RuntimeException {

    private final String parameterId;

    public AccountTypeParameterNotFoundException(String parameterId) {
        super("Account type parameter not found with id " + parameterId);
        this.parameterId = parameterId;
    }
}
