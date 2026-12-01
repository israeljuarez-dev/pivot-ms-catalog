package com.proyecto_final.ms_catalog.infrastructure.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "catalog.cache")
public record CatalogCacheProperties(Duration ttl) {
}