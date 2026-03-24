package com.sugarfit.template.modules.example.mapper;

import com.sugarfit.template.modules.example.dto.request.ExampleRequest;
import com.sugarfit.template.modules.example.dto.response.ExampleResponse;
import com.sugarfit.template.modules.example.model.ExampleRecord;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ExampleMapperTest {

    @Test
    void toEntity_shouldMapUserIdAndValue() {
        ExampleRequest request = new ExampleRequest("user-42", 100);

        ExampleRecord entity = ExampleMapper.toEntity(request);

        assertNotNull(entity);
        assertEquals("user-42", entity.getUserId());
        assertEquals(100, entity.getValue());
    }

    @Test
    void toEntity_shouldSetStatusToSuccess() {
        ExampleRequest request = new ExampleRequest("abc", 1);

        ExampleRecord entity = ExampleMapper.toEntity(request);

        assertEquals("SUCCESS", entity.getStatus());
    }

    @Test
    void toResponse_shouldMapIdToRequestIdAndStatus() {
        UUID id = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");
        ExampleRecord record = ExampleRecord.builder()
                .id(id)
                .userId("u1")
                .value(10)
                .status("SUCCESS")
                .build();

        ExampleResponse response = ExampleMapper.toResponse(record);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee", response.getRequestId());
    }
}
