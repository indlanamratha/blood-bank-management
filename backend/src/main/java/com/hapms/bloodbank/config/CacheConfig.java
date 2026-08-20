package com.hapms.bloodbank.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Caching configuration for read-heavy endpoints.
 *
 * Inventory-level lookups (e.g. "how many O- units are available") are
 * read far more often than the underlying data changes, so caching these
 * responses cuts database round-trips under concurrent load — this is
 * the caching layer referenced in the project summary.
 *
 * Uses Spring's in-memory ConcurrentMapCacheManager here for a
 * self-contained, dependency-free setup. In the AWS deployment this is
 * intended to be swapped for Amazon ElastiCache (Redis) — see
 * infrastructure/README.md — so cached data is shared correctly across
 * multiple backend instances sitting behind the load balancer, instead
 * of each instance caching independently.
 */
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("inventoryCounts", "donorLookups");
    }
}
