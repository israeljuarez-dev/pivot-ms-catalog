package com.proyecto_final.ms_catalog.support;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateCustomerProfileDto;
import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateCustomerProfileDto;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Object Mother: crea instancias válidas y nuevas de CustomerProfile y sus DTOs para los tests.
 * Cada método devuelve una instancia nueva; nunca se comparte una misma referencia entre tests.
 */
public final class CustomerProfileMother {

    public static final String VALID_PROFILE_ID = "profile-001";
    public static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    private CustomerProfileMother() {
    }

    public static CustomerProfile activeVipProfile() {
        return CustomerProfile.builder()
                .id(VALID_PROFILE_ID)
                .code(ProfileCodeEnum.VIP)
                .customerType(CustomerTypeEnum.PERSONAL)
                .isCreditCardRequired(true)
                .minimumDailyAverageBalance(new BigDecimal("2000.00"))
                .isMaintenanceFeeExempt(false)
                .description("VIP personal profile")
                .isActive(true)
                .createdAt(FIXED_INSTANT)
                .updatedAt(FIXED_INSTANT)
                .build();
    }

    public static CustomerProfile activePymeProfile() {
        return CustomerProfile.builder()
                .id("profile-002")
                .code(ProfileCodeEnum.PYME)
                .customerType(CustomerTypeEnum.BUSINESS)
                .isCreditCardRequired(true)
                .minimumDailyAverageBalance(null)
                .isMaintenanceFeeExempt(true)
                .description("PYME business profile")
                .isActive(true)
                .createdAt(FIXED_INSTANT)
                .updatedAt(FIXED_INSTANT)
                .build();
    }

    public static CreateCustomerProfileDto createVipDto() {
        return CreateCustomerProfileDto.builder()
                .code(ProfileCodeEnum.VIP)
                .customerType(CustomerTypeEnum.PERSONAL)
                .isCreditCardRequired(true)
                .minimumDailyAverageBalance(new BigDecimal("2000.00"))
                .isMaintenanceFeeExempt(false)
                .description("VIP personal profile")
                .build();
    }

    public static CreateCustomerProfileDto createPymeDto() {
        return CreateCustomerProfileDto.builder()
                .code(ProfileCodeEnum.PYME)
                .customerType(CustomerTypeEnum.BUSINESS)
                .isCreditCardRequired(true)
                .minimumDailyAverageBalance(null)
                .isMaintenanceFeeExempt(true)
                .description("PYME business profile")
                .build();
    }

    public static UpdateCustomerProfileDto updateVipDto(String profileId) {
        return UpdateCustomerProfileDto.builder()
                .profileId(profileId)
                .isCreditCardRequired(true)
                .minimumDailyAverageBalance(new BigDecimal("2500.00"))
                .isMaintenanceFeeExempt(false)
                .description("Updated VIP personal profile")
                .build();
    }
}
