package com.sugarfit.template.modules.example.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payload for /example processing")
public class ExampleRequest {

    @NotBlank(message = "must not be blank")
    @Schema(description = "Unique user identifier", example = "123")
    private String userId;

    @NotNull(message = "must not be null")
    @Min(value = 1, message = "must be greater than or equal to 1")
    @Schema(description = "Sample numeric value to process", example = "42", minimum = "1")
    private Integer value;
}
