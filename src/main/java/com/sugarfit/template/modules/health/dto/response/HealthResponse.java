package com.sugarfit.template.modules.health.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;

@Value
@Builder
@Schema(description = "Health status of the running application")
public class HealthResponse {
    @Schema(example = "UP")
    String status;
    @Schema(example = "2026-03-24T09:30:15.000Z")
    Instant startedAt;
    @Schema(example = "125")
    long uptimeSeconds;
    @Schema(description = "Dependency-wise health details for downstream systems")
    Map<String, HealthDependencyResponse> dependencies;
}
