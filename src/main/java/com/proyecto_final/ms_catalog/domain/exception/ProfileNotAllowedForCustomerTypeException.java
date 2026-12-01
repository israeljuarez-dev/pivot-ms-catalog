package com.proyecto_final.ms_catalog.domain.exception;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import lombok.Getter;

/**
 * Se lanza cuando el perfil no se ofrece al tipo de cliente indicado.
 */
@Getter
public class ProfileNotAllowedForCustomerTypeException extends RuntimeException {

    private final ProfileCodeEnum code;

    private final CustomerTypeEnum customerType;

    public ProfileNotAllowedForCustomerTypeException(ProfileCodeEnum code, CustomerTypeEnum customerType) {
        super("Profile " + code + " is not allowed for customer type " + customerType);
        this.code = code;
        this.customerType = customerType;
    }
}
