package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_catalog.application.port.out.CustomerProfileRepositoryPort;
import com.proyecto_final.ms_catalog.domain.model.CustomerProfile;
import com.proyecto_final.ms_catalog.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.ProfileCodeEnum;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.cache.RedisJsonCacheSupport;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity.CustomerProfileEntity;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.mapper.CustomerProfilePersistenceMapper;
import com.proyecto_final.ms_catalog.infrastructure.config.CatalogCacheProperties;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Implementa el puerto de salida de perfiles de cliente sobre Spring Data MongoDB,
 * con una cache de lectura en Redis delante del repositorio (cache-aside).
 * El repositorio es la fuente de verdad; la cache solo acelera las lecturas y se
 * invalida en cada escritura, nunca al revés.
 */
@Component
@RequiredArgsConstructor
public class CustomerProfileCacheAdapter implements CustomerProfileRepositoryPort {

    private static final String ALL_PROFILES_KEY = "ms-catalog:customer-profiles:all";
    private static final String PROFILE_BY_ID_KEY_PREFIX = "ms-catalog:customer-profiles:id:";

    private final CustomerProfileRepository customerProfileRepository;
    private final CustomerProfilePersistenceMapper customerProfilePersistenceMapper;
    private final RedisJsonCacheSupport redisJsonCacheSupport;
    private final CatalogCacheProperties catalogCacheProperties;

    @Override
    public Single<CustomerProfile> save(CustomerProfile customerProfile) {
        return customerProfileRepository.save(customerProfilePersistenceMapper.toEntity(customerProfile))
                .map(customerProfilePersistenceMapper::toDomain)
                .flatMap(saved -> evictCaches(saved.getId()).andThen(Single.just(saved)));
    }

    @Override
    public Maybe<CustomerProfile> findActiveById(String profileId) {
        String key = PROFILE_BY_ID_KEY_PREFIX + profileId;
        return redisJsonCacheSupport.get(key, CustomerProfileEntity.class)
                .switchIfEmpty(fetchAndCacheById(profileId, key))
                .map(customerProfilePersistenceMapper::toDomain);
    }

    @Override
    public Flowable<CustomerProfile> findAllActive() {
        return redisJsonCacheSupport.getList(ALL_PROFILES_KEY, CustomerProfileEntity.class)
                .flatMap(this::useCachedOrFetchAll)
                .flattenAsFlowable(entities -> entities)
                .map(customerProfilePersistenceMapper::toDomain);
    }

    @Override
    public Single<Boolean> existsActiveByCodeAndCustomerType(ProfileCodeEnum code, CustomerTypeEnum customerType) {
        return customerProfileRepository.existsByCodeAndCustomerTypeAndIsActiveTrue(code, customerType);
    }

    @Override
    public Maybe<CustomerProfile> findActiveByCodeAndCustomerType(ProfileCodeEnum code, CustomerTypeEnum customerType) {
        return customerProfileRepository.findByCodeAndCustomerTypeAndIsActiveTrue(code, customerType)
                .map(customerProfilePersistenceMapper::toDomain);
    }

    private Maybe<CustomerProfileEntity> fetchAndCacheById(String profileId, String key) {
        return customerProfileRepository.findByIdAndIsActiveTrue(profileId)
                .flatMap(entity -> redisJsonCacheSupport.put(key, entity, catalogCacheProperties.ttl())
                        .andThen(Maybe.just(entity)));
    }

    private Single<List<CustomerProfileEntity>> useCachedOrFetchAll(List<CustomerProfileEntity> cached) {
        return cached.isEmpty() ? fetchAndCacheAll() : Single.just(cached);
    }

    private Single<List<CustomerProfileEntity>> fetchAndCacheAll() {
        return customerProfileRepository.findByIsActiveTrue()
                .toList()
                .flatMap(entities -> redisJsonCacheSupport.put(ALL_PROFILES_KEY, entities, catalogCacheProperties.ttl())
                        .andThen(Single.just(entities)));
    }

    private Completable evictCaches(String profileId) {
        return redisJsonCacheSupport.evict(ALL_PROFILES_KEY)
                .andThen(redisJsonCacheSupport.evict(PROFILE_BY_ID_KEY_PREFIX + profileId));
    }
}