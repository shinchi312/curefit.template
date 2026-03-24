package com.sugarfit.template.modules.health.repository.impl;

import com.sugarfit.template.modules.health.model.ApplicationHealth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DependencyHealthRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private CacheManager cacheManager;

    @InjectMocks
    private DependencyHealthRepository repository;

    @Test
    void getCurrentHealth_shouldReturnUpWhenBothDependenciesHealthy() {
        when(jdbcTemplate.queryForObject(eq("SELECT 1"), eq(Integer.class))).thenReturn(1);

        Cache mockCache = mock(Cache.class);
        Cache.ValueWrapper mockWrapper = mock(Cache.ValueWrapper.class);
        when(mockWrapper.get()).thenReturn("ok");
        when(mockCache.get(anyString())).thenReturn(mockWrapper);
        when(cacheManager.getCache("healthProbeCache")).thenReturn(mockCache);

        ApplicationHealth health = repository.getCurrentHealth();

        assertEquals("UP", health.getStatus());
        assertEquals("UP", health.getDependencies().get("database").getStatus());
        assertEquals("UP", health.getDependencies().get("cache").getStatus());
    }

    @Test
    void getCurrentHealth_shouldReturnDegradedWhenDatabaseFails() {
        when(jdbcTemplate.queryForObject(eq("SELECT 1"), eq(Integer.class)))
                .thenThrow(new RuntimeException("Connection refused"));

        Cache mockCache = mock(Cache.class);
        Cache.ValueWrapper mockWrapper = mock(Cache.ValueWrapper.class);
        when(mockWrapper.get()).thenReturn("ok");
        when(mockCache.get(anyString())).thenReturn(mockWrapper);
        when(cacheManager.getCache("healthProbeCache")).thenReturn(mockCache);

        ApplicationHealth health = repository.getCurrentHealth();

        assertEquals("DEGRADED", health.getStatus());
        assertEquals("DOWN", health.getDependencies().get("database").getStatus());
        assertTrue(health.getDependencies().get("database").getDetails().contains("Connection refused"));
    }

    @Test
    void getCurrentHealth_shouldReturnDegradedWhenCacheIsNull() {
        when(jdbcTemplate.queryForObject(eq("SELECT 1"), eq(Integer.class))).thenReturn(1);
        when(cacheManager.getCache("healthProbeCache")).thenReturn(null);

        ApplicationHealth health = repository.getCurrentHealth();

        assertEquals("DEGRADED", health.getStatus());
        assertEquals("UP", health.getDependencies().get("database").getStatus());
        assertEquals("DOWN", health.getDependencies().get("cache").getStatus());
    }

    @Test
    void getCurrentHealth_shouldReturnDegradedWhenCacheRoundTripFails() {
        when(jdbcTemplate.queryForObject(eq("SELECT 1"), eq(Integer.class))).thenReturn(1);

        Cache mockCache = mock(Cache.class);
        when(mockCache.get(anyString())).thenReturn(null);
        when(cacheManager.getCache("healthProbeCache")).thenReturn(mockCache);

        ApplicationHealth health = repository.getCurrentHealth();

        assertEquals("DEGRADED", health.getStatus());
        assertEquals("DOWN", health.getDependencies().get("cache").getStatus());
    }

    @Test
    void getCurrentHealth_shouldIncludeUptimeAndStartedAt() {
        when(jdbcTemplate.queryForObject(eq("SELECT 1"), eq(Integer.class))).thenReturn(1);

        Cache mockCache = mock(Cache.class);
        Cache.ValueWrapper mockWrapper = mock(Cache.ValueWrapper.class);
        when(mockWrapper.get()).thenReturn("ok");
        when(mockCache.get(anyString())).thenReturn(mockWrapper);
        when(cacheManager.getCache("healthProbeCache")).thenReturn(mockCache);

        ApplicationHealth health = repository.getCurrentHealth();

        assertNotNull(health.getStartedAt());
        assertTrue(health.getUptimeSeconds() >= 0);
    }
}
