package com.sugarfit.template.modules.health.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;

@Value
@Builder
public class ApplicationHealth {
    String status;
    Instant startedAt;
    long uptimeSeconds;
    Map<String, DependencyHealth> dependencies;
}
