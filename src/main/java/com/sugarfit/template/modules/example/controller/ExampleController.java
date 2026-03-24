package com.sugarfit.template.modules.example.controller;

import com.sugarfit.template.common.exception.ApiErrorResponse;
import com.sugarfit.template.modules.example.dto.request.ExampleRequest;
import com.sugarfit.template.modules.example.dto.response.ExampleResponse;
import com.sugarfit.template.modules.example.service.ExampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Example", description = "Sample endpoint to demonstrate service template flow")
public class ExampleController {

    private final ExampleService exampleService;

    @PostMapping("/example")
    @Operation(summary = "Process example payload", description = "Accepts user/value and returns status + generated requestId")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Processed successfully",
                    content = @Content(schema = @Schema(implementation = ExampleResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected failure",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ExampleResponse> process(@Valid @RequestBody ExampleRequest request) {
        ExampleResponse response = exampleService.process(request);
        return ResponseEntity.ok(response);
    }
}
