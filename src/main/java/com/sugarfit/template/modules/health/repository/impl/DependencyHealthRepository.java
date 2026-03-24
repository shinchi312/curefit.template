package com.sugarfit.template.modules.health.repository.impl;

import com.sugarfit.template.modules.health.model.ApplicationHealth;
import com.sugarfit.template.modules.health.model.DependencyHealth;
import com.sugarfit.template.modules.health.repository.HealthRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DependencyHealthRepository implements HealthRepository {

    private static final String UP = "UP";
    private static final String DOWN = "DOWN";
    private static final String DEGRADED = "DEGRADED";
    private static final String HEALTH_CACHE_NAME = "healthProbeCache";

    private final JdbcTemplate jdbcTemplate;
    private final CacheManager cacheManager;
    private final Instant startedAt = Instant.now();

    @Override
    public ApplicationHealth getCurrentHealth() {
        Map<String, DependencyHealth> dependencies = new LinkedHashMap<>();
        dependencies.put("database", checkDatabase());
        dependencies.put("cache", checkCache());

        boolean allUp = dependencies.values().stream()
                .allMatch(value -> UP.equals(value.getStatus()));
        String overallStatus = allUp ? UP : DEGRADED;
        long uptime = Duration.between(startedAt, Instant.now()).getSeconds();

        return ApplicationHealth.builder()
                .status(overallStatus)
                .startedAt(startedAt)
                .uptimeSeconds(uptime)
                .dependencies(dependencies)
                .build();
    }

    private DependencyHealth checkDatabase() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (Integer.valueOf(1).equals(result)) {
                return DependencyHealth.builder()
                        .status(UP)
                        .details("Database query succeeded")
                        .build();
            }
            return DependencyHealth.builder()
                    .status(DOWN)
                    .details("Unexpected database probe result: " + result)
                    .build();
        } catch (Exception exception) {
            return DependencyHealth.builder()
                    .status(DOWN)
                    .details(formatException(exception))
                    .build();
        }
    }

    private DependencyHealth checkCache() {
        try {
            Cache cache = cacheManager.getCache(HEALTH_CACHE_NAME);
            if (cache == null) {
                return DependencyHealth.builder()
                        .status(DOWN)
                        .details("Cache '" + HEALTH_CACHE_NAME + "' is not configured")
                        .build();
            }

            String key = "health-probe-" + UUID.randomUUID();
            cache.put(key, "ok");
            Cache.ValueWrapper valueWrapper = cache.get(key);
            cache.evict(key);

            boolean cacheRoundTripOk = valueWrapper != null && "ok".equals(valueWrapper.get());
            if (cacheRoundTripOk) {
                return DependencyHealth.builder()
                        .status(UP)
                        .details("Cache round-trip succeeded")
                        .build();
            }
            return DependencyHealth.builder()
                    .status(DOWN)
                    .details("Cache round-trip failed")
                    .build();
        } catch (Exception exception) {
            return DependencyHealth.builder()
                    .status(DOWN)
                    .details(formatException(exception))
                    .build();
        }
    }

    private String formatException(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }
        return exception.getClass().getSimpleName() + ": " + message;
    }
}
