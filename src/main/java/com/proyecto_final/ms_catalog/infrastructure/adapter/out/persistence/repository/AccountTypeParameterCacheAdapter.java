package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_catalog.application.port.out.AccountTypeParameterRepositoryPort;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeEnum;
import com.proyecto_final.ms_catalog.domain.model.AccountTypeParameter;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.cache.RedisJsonCacheSupport;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.entity.AccountTypeParameterEntity;
import com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.mapper.AccountTypeParameterPersistenceMapper;
import com.proyecto_final.ms_catalog.infrastructure.config.CatalogCacheProperties;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountTypeParameterCacheAdapter implements AccountTypeParameterRepositoryPort {

    private static final String ALL_PARAMETERS_KEY = "ms-catalog:account-type-parameters:all";
    private static final String PARAMETER_BY_ID_KEY_PREFIX = "ms-catalog:account-type-parameters:id:";

    private final AccountTypeParameterRepository accountTypeParameterRepository;
    private final AccountTypeParameterPersistenceMapper accountTypeParameterPersistenceMapper;
    private final RedisJsonCacheSupport redisJsonCacheSupport;
    private final CatalogCacheProperties catalogCacheProperties;

    @Override
    public Single<AccountTypeParameter> save(AccountTypeParameter accountTypeParameter) {
        return accountTypeParameterRepository
                .save(accountTypeParameterPersistenceMapper.toEntity(accountTypeParameter))
                .map(accountTypeParameterPersistenceMapper::toDomain)
                .flatMap(saved -> evictCaches(saved.getId()).andThen(Single.just(saved)));
    }

    @Override
    public Maybe<AccountTypeParameter> findActiveById(String parameterId) {
        String key = PARAMETER_BY_ID_KEY_PREFIX + parameterId;
        return redisJsonCacheSupport.get(key, AccountTypeParameterEntity.class)
                .switchIfEmpty(fetchAndCacheById(parameterId, key))
                .map(accountTypeParameterPersistenceMapper::toDomain);
    }

    @Override
    public Flowable<AccountTypeParameter> findAllActive() {
        return redisJsonCacheSupport.getList(ALL_PARAMETERS_KEY, AccountTypeParameterEntity.class)
                .flatMap(this::useCachedOrFetchAll)
                .flattenAsFlowable(entities -> entities)
                .map(accountTypeParameterPersistenceMapper::toDomain);
    }

    @Override
    public Single<Boolean> existsActiveByAccountType(AccountTypeEnum accountType) {
        return accountTypeParameterRepository.existsByAccountTypeAndIsActiveTrue(accountType);
    }

    private Maybe<AccountTypeParameterEntity> fetchAndCacheById(String parameterId, String key) {
        return accountTypeParameterRepository.findByIdAndIsActiveTrue(parameterId)
                .flatMap(entity -> redisJsonCacheSupport.put(key, entity, catalogCacheProperties.ttl())
                        .andThen(Maybe.just(entity)));
    }

    private Single<List<AccountTypeParameterEntity>> useCachedOrFetchAll(List<AccountTypeParameterEntity> cached) {
        return cached.isEmpty() ? fetchAndCacheAll() : Single.just(cached);
    }

    private Single<List<AccountTypeParameterEntity>> fetchAndCacheAll() {
        return accountTypeParameterRepository.findByIsActiveTrue()
                .toList()
                .flatMap(entities -> redisJsonCacheSupport
                        .put(ALL_PARAMETERS_KEY, entities, catalogCacheProperties.ttl())
                        .andThen(Single.just(entities)));
    }

    private Completable evictCaches(String parameterId) {
        return redisJsonCacheSupport.evict(ALL_PARAMETERS_KEY)
                .andThen(redisJsonCacheSupport.evict(PARAMETER_BY_ID_KEY_PREFIX + parameterId));
    }
}
