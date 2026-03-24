package com.sugarfit.template.modules.health.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(description = "Individual downstream dependency health")
public class HealthDependencyResponse {
    @Schema(example = "UP")
    String status;
    @Schema(example = "Database query succeeded")
    String details;
}
