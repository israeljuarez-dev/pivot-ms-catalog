package com.proyecto_final.ms_catalog.application.port.in.use_cases;

import io.reactivex.rxjava3.core.Completable;

public interface DeleteCustomerProfileUseCase {
    Completable delete(String profileId);
}
