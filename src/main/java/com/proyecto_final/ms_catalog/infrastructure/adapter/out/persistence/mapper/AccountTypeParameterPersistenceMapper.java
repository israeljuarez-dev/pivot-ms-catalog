package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.mapper;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity.AccountTypeParameterEntity;
import org.springframework.stereotype.Component;

@Component
public class AccountTypeParameterPersistenceMapper {

    public AccountTypeParameterEntity toEntity(AccountTypeParameter accountTypeParameter) {
        return AccountTypeParameterEntity.builder()
                .id(accountTypeParameter.getId())
                .accountType(accountTypeParameter.getAccountType())
                .minimumOpeningAmount(accountTypeParameter.getMinimumOpeningAmount())
                .freeMonthlyTransactionLimit(accountTypeParameter.getFreeMonthlyTransactionLimit())
                .extraTransactionFee(accountTypeParameter.getExtraTransactionFee())
                .isActive(accountTypeParameter.isActive())
                .createdAt(accountTypeParameter.getCreatedAt())
                .updatedAt(accountTypeParameter.getUpdatedAt())
                .build();
    }

    public AccountTypeParameter toDomain(AccountTypeParameterEntity entity) {
        return AccountTypeParameter.builder()
                .id(entity.getId())
                .accountType(entity.getAccountType())
                .minimumOpeningAmount(entity.getMinimumOpeningAmount())
                .freeMonthlyTransactionLimit(entity.getFreeMonthlyTransactionLimit())
                .extraTransactionFee(entity.getExtraTransactionFee())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
