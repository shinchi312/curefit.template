package com.sugarfit.template.common.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
@Schema(description = "Standard error payload returned by the API")
public class ApiErrorResponse {

    @Schema(example = "2026-03-24T09:30:15.000Z")
    Instant timestamp;
    @Schema(example = "400")
    int status;
    @Schema(example = "Bad Request")
    String error;
    @Schema(example = "userId must not be blank")
    String message;
    @Schema(example = "/example")
    String path;
    @Schema(example = "c95ad2fa-2b2d-4f30-a8fc-6d4d8b3b93c8")
    String requestId;
}
