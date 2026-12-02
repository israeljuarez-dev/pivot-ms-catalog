package com.proyecto_final.ms_catalog.application.port.in.use_cases;

import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import io.reactivex.rxjava3.core.Single;

/**
 * Caso de uso: obtener las condiciones de un perfil por su código y tipo de cliente.
 * Lo consume ms-account para validar la apertura de cuentas VIP/PYME.
 */
public interface FindCustomerProfileByCodeUseCase {

    Single<CustomerProfile> findByCodeAndCustomerType(ProfileCodeEnum code, CustomerTypeEnum customerType);
}
