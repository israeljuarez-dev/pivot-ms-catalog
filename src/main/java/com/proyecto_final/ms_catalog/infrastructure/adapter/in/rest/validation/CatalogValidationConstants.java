package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CatalogValidationConstants {

    public static final int AMOUNT_INTEGER_DIGITS = 12;
    public static final int AMOUNT_FRACTION_DIGITS = 2;
    public static final int DESCRIPTION_MAX_LENGTH = 200;
}
