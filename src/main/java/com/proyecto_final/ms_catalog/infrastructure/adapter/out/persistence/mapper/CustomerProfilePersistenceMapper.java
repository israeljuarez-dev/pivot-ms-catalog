package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.mapper;

import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity.CustomerProfileEntity;
import org.springframework.stereotype.Component;

@Component
public class CustomerProfilePersistenceMapper {

    public CustomerProfileEntity toEntity(CustomerProfile customerProfile) {
        return CustomerProfileEntity.builder()
                .id(customerProfile.getId())
                .code(customerProfile.getCode())
                .customerType(customerProfile.getCustomerType())
                .isCreditCardRequired(customerProfile.isCreditCardRequired())
                .minimumDailyAverageBalance(customerProfile.getMinimumDailyAverageBalance())
                .isMaintenanceFeeExempt(customerProfile.isMaintenanceFeeExempt())
                .description(customerProfile.getDescription())
                .isActive(customerProfile.isActive())
                .createdAt(customerProfile.getCreatedAt())
                .updatedAt(customerProfile.getUpdatedAt())
                .build();
    }

    public CustomerProfile toDomain(CustomerProfileEntity entity) {
        return CustomerProfile.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .customerType(entity.getCustomerType())
                .isCreditCardRequired(entity.getIsCreditCardRequired())
                .minimumDailyAverageBalance(entity.getMinimumDailyAverageBalance())
                .isMaintenanceFeeExempt(entity.getIsMaintenanceFeeExempt())
                .description(entity.getDescription())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
