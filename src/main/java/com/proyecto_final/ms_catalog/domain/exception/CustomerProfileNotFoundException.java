package com.proyecto_final.ms_catalog.domain.exception;

import lombok.Getter;

/**
 * Se lanza cuando no existe un perfil de cliente activo con el identificador recibido.
 */
@Getter
public class CustomerProfileNotFoundException extends RuntimeException {

    private final String profileId;

    public CustomerProfileNotFoundException(String profileId) {
        super("Customer profile not found with id " + profileId);
        this.profileId = profileId;
    }
}