package com.proyecto_final.ms_catalog.domain.exception;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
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

    public CustomerProfileNotFoundException(ProfileCodeEnum code, CustomerTypeEnum customerType) {
        super("Customer profile not configured for code " + code + " and customer type " + customerType);
        this.profileId = null;
    }
}