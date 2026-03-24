package com.sugarfit.template.modules.example.mapper;

import com.sugarfit.template.modules.example.dto.request.ExampleRequest;
import com.sugarfit.template.modules.example.dto.response.ExampleResponse;
import com.sugarfit.template.modules.example.model.ExampleRecord;

public final class ExampleMapper {

    private ExampleMapper() {
    }

    public static ExampleRecord toEntity(ExampleRequest request) {
        return ExampleRecord.builder()
                .userId(request.getUserId())
                .value(request.getValue())
                .status("SUCCESS")
                .build();
    }

    public static ExampleResponse toResponse(ExampleRecord record) {
        return ExampleResponse.builder()
                .status(record.getStatus())
                .requestId(record.getId().toString())
                .build();
    }
}
