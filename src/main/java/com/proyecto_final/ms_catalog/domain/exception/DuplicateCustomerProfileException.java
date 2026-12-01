package com.proyecto_final.ms_catalog.domain.exception;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import lombok.Getter;

/**
 * Se lanza cuando ya existe un perfil activo con el mismo código para el mismo tipo de cliente.
 */
@Getter
public class DuplicateCustomerProfileException extends RuntimeException {

    private final ProfileCodeEnum code;

    private final CustomerTypeEnum customerType;

    public DuplicateCustomerProfileException(ProfileCodeEnum code, CustomerTypeEnum customerType) {
        super("An active profile " + code + " already exists for customer type " + customerType);
        this.code = code;
        this.customerType = customerType;
    }
}