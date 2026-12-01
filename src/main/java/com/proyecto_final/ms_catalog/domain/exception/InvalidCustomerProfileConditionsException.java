package com.proyecto_final.ms_catalog.domain.exception;

import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import lombok.Getter;

/**
 * Se lanza cuando las condiciones recibidas no corresponden al perfil indicado.
 */
@Getter
public class InvalidCustomerProfileConditionsException extends RuntimeException {

    private final ProfileCodeEnum code;

    public InvalidCustomerProfileConditionsException(ProfileCodeEnum code) {
        super("The received conditions do not match profile " + code);
        this.code = code;
    }
}