package com.sugarfit.template.modules.health.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DependencyHealth {
    String status;
    String details;
}
