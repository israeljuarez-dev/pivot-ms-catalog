package com.proyecto_final.ms_catalog.infrastructure.adapter.out.persistence.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Soporte reutilizable de cache en Redis. Un fallo de Redis (lectura, escritura o
 * serialización) nunca tumba la operación: se registra como advertencia y se trata
 * como cache miss (lectura) o no-op (escritura/evicción).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisJsonCacheSupport {

    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;
    private final ObjectMapper objectMapper;

    public <T> Maybe<T> get(String key, Class<T> type) {
        return Flowable.fromPublisher(reactiveStringRedisTemplate.opsForValue().get(key))
                .firstElement()
                .map(json -> objectMapper.readValue(json, type))
                .onErrorResumeNext(error -> {
                    log.warn("Cache read failed for key {}, falling back to the source", key, error);
                    return Maybe.empty();
                });
    }

    public <T> Single<List<T>> getList(String key, Class<T> type) {
        return Flowable.fromPublisher(reactiveStringRedisTemplate.opsForValue().get(key))
                .firstElement()
                .map(json -> this.<T>readList(json, type))
                .switchIfEmpty(Maybe.just(List.of()))
                .toSingle()
                .onErrorResumeNext(error -> {
                    log.warn("Cache read failed for key {}, falling back to the source", key, error);
                    return Single.just(List.of());
                });
    }

    public Completable put(String key, Object value, Duration ttl) {
        return Completable.defer(() -> {
            String json = writeAsJson(value);
            return Flowable.fromPublisher(reactiveStringRedisTemplate.opsForValue().set(key, json, ttl))
                    .ignoreElements();
        }).onErrorResumeNext(error -> {
            log.warn("Cache write failed for key {}, the source of truth is unaffected", key, error);
            return Completable.complete();
        });
    }

    public Completable evict(String key) {
        return Flowable.fromPublisher(reactiveStringRedisTemplate.opsForValue().delete(key))
                .ignoreElements()
                .onErrorResumeNext(error -> {
                    log.warn("Cache eviction failed for key {}, stale data may be served until it expires",
                            key, error);
                    return Completable.complete();
                });
    }

    private String writeAsJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize value for cache", exception);
        }
    }

    private <T> List<T> readList(String json, Class<T> type) {
        try {
            return objectMapper.readerForListOf(type).readValue(json);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not deserialize cached list", exception);
        }
    }
}