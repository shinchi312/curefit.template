package com.sugarfit.template.modules.health.service.impl;

import com.sugarfit.template.modules.health.dto.response.HealthResponse;
import com.sugarfit.template.modules.health.dto.response.HealthDependencyResponse;
import com.sugarfit.template.modules.health.model.ApplicationHealth;
import com.sugarfit.template.modules.health.repository.HealthRepository;
import com.sugarfit.template.modules.health.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    private final HealthRepository healthRepository;

    @Override
    public HealthResponse getHealth() {
        ApplicationHealth health = healthRepository.getCurrentHealth();
        Map<String, HealthDependencyResponse> dependencies = health.getDependencies().entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> HealthDependencyResponse.builder()
                                .status(entry.getValue().getStatus())
                                .details(entry.getValue().getDetails())
                                .build()
                ));

        return HealthResponse.builder()
                .status(health.getStatus())
                .startedAt(health.getStartedAt())
                .uptimeSeconds(health.getUptimeSeconds())
                .dependencies(dependencies)
                .build();
    }
}
