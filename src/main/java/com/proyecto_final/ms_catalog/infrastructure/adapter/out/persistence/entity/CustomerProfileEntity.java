package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity;

import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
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

@Document(collection = "customer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomerProfileEntity {

    @Id
    @EqualsAndHashCode.Include
    private String id;

    private ProfileCodeEnum code;

    private CustomerTypeEnum customerType;

    private Boolean isCreditCardRequired;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal minimumDailyAverageBalance;

    private Boolean isMaintenanceFeeExempt;

    private String description;

    private Boolean isActive;

    private Instant createdAt;

    private Instant updatedAt;
}
