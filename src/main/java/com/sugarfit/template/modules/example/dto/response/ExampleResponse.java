package com.sugarfit.template.modules.example.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(description = "Response returned after successful /example processing")
public class ExampleResponse {
    @Schema(example = "SUCCESS")
    String status;
    @Schema(example = "2e2f9931-2f57-4be3-95ab-5ed71c1305d4")
    String requestId;
}
