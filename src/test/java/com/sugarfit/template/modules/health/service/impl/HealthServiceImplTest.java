package com.sugarfit.template.modules.health.service.impl;

import com.sugarfit.template.modules.health.dto.response.HealthResponse;
import com.sugarfit.template.modules.health.model.ApplicationHealth;
import com.sugarfit.template.modules.health.model.DependencyHealth;
import com.sugarfit.template.modules.health.repository.HealthRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthServiceImplTest {

    @Mock
    private HealthRepository healthRepository;

    @InjectMocks
    private HealthServiceImpl healthService;

    @Test
    void getHealth_shouldReturnUpWhenAllDependenciesUp() {
        Instant startedAt = Instant.parse("2026-01-01T00:00:00Z");
        ApplicationHealth health = ApplicationHealth.builder()
                .status("UP")
                .startedAt(startedAt)
                .uptimeSeconds(3600)
                .dependencies(Map.of(
                        "database", DependencyHealth.builder().status("UP").details("ok").build(),
                        "cache", DependencyHealth.builder().status("UP").details("ok").build()))
                .build();
        when(healthRepository.getCurrentHealth()).thenReturn(health);

        HealthResponse response = healthService.getHealth();

        assertNotNull(response);
        assertEquals("UP", response.getStatus());
        assertEquals(startedAt, response.getStartedAt());
        assertEquals(3600, response.getUptimeSeconds());
    }

    @Test
    void getHealth_shouldReturnDegradedWhenAnyDependencyDown() {
        ApplicationHealth health = ApplicationHealth.builder()
                .status("DEGRADED")
                .startedAt(Instant.now())
                .uptimeSeconds(100)
                .dependencies(Map.of(
                        "database", DependencyHealth.builder().status("UP").details("ok").build(),
                        "cache", DependencyHealth.builder().status("DOWN").details("Cache unavailable").build()))
                .build();
        when(healthRepository.getCurrentHealth()).thenReturn(health);

        HealthResponse response = healthService.getHealth();

        assertEquals("DEGRADED", response.getStatus());
    }

    @Test
    void getHealth_shouldMapDependencyDetailsCorrectly() {
        ApplicationHealth health = ApplicationHealth.builder()
                .status("UP")
                .startedAt(Instant.now())
                .uptimeSeconds(50)
                .dependencies(Map.of(
                        "database",
                        DependencyHealth.builder().status("UP").details("Database query succeeded").build()))
                .build();
        when(healthRepository.getCurrentHealth()).thenReturn(health);

        HealthResponse response = healthService.getHealth();

        assertNotNull(response.getDependencies());
        assertEquals(1, response.getDependencies().size());
        assertEquals("UP", response.getDependencies().get("database").getStatus());
        assertEquals("Database query succeeded", response.getDependencies().get("database").getDetails());
    }
}
