package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.mapper;

import com.proyecto_final.ms_catalog.application.port.in.dto.request.CreateCustomerProfileDto;
import com.proyecto_final.ms_catalog.application.port.in.dto.request.UpdateCustomerProfileDto;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.CreateCustomerProfileRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.UpdateCustomerProfileRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response.CustomerProfileResponseDto;
import org.springframework.stereotype.Component;

@Component
public class CustomerProfileRestMapper {

    public CreateCustomerProfileDto toCreateDto(CreateCustomerProfileRequestDto request) {
        return CreateCustomerProfileDto.builder()
                .code(request.code())
                .customerType(request.customerType())
                .isCreditCardRequired(request.isCreditCardRequired())
                .minimumDailyAverageBalance(request.minimumDailyAverageBalance())
                .isMaintenanceFeeExempt(request.isMaintenanceFeeExempt())
                .description(request.description())
                .build();
    }

    public UpdateCustomerProfileDto toUpdateDto(String profileId, UpdateCustomerProfileRequestDto request) {
        return UpdateCustomerProfileDto.builder()
                .profileId(profileId)
                .isCreditCardRequired(request.isCreditCardRequired())
                .minimumDailyAverageBalance(request.minimumDailyAverageBalance())
                .isMaintenanceFeeExempt(request.isMaintenanceFeeExempt())
                .description(request.description())
                .build();
    }

    public CustomerProfileResponseDto toResponse(CustomerProfile customerProfile) {
        return CustomerProfileResponseDto.builder()
                .id(customerProfile.getId())
                .code(customerProfile.getCode())
                .customerType(customerProfile.getCustomerType())
                .isCreditCardRequired(customerProfile.isCreditCardRequired())
                .minimumDailyAverageBalance(customerProfile.getMinimumDailyAverageBalance())
                .isMaintenanceFeeExempt(customerProfile.isMaintenanceFeeExempt())
                .description(customerProfile.getDescription())
                .createdAt(customerProfile.getCreatedAt())
                .updatedAt(customerProfile.getUpdatedAt())
                .build();
    }
}