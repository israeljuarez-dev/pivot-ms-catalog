package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity;

import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document(collection = "account_type_parameters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AccountTypeParameterEntity {

    @Id
    @EqualsAndHashCode.Include
    private String id;

    private AccountTypeEnum accountType;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal minimumOpeningAmount;

    private Integer freeMonthlyTransactionLimit;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal extraTransactionFee;

    private Boolean isActive;

    private Instant createdAt;

    private Instant updatedAt;
}
