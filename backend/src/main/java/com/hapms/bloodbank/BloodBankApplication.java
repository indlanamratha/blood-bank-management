package com.hapms.bloodbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Entry point for the Blood Bank Management backend.
 *
 * Caching is enabled at the application level (see config/CacheConfig.java)
 * to reduce database load for read-heavy endpoints like inventory lookups,
 * which are queried far more often than they change.
 */
@SpringBootApplication
@EnableCaching
public class BloodBankApplication {
    public static void main(String[] args) {
        SpringApplication.run(BloodBankApplication.class, args);
    }
}
