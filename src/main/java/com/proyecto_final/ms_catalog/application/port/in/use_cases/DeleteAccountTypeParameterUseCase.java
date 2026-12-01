package com.proyecto_final.ms_catalog.application.port.in.use_cases;

import io.reactivex.rxjava3.core.Completable;

public interface DeleteAccountTypeParameterUseCase {
    Completable delete(String parameterId);
}