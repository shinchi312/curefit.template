package com.sugarfit.template.modules.example.service.impl;

import com.sugarfit.template.modules.example.dto.request.ExampleRequest;
import com.sugarfit.template.modules.example.dto.response.ExampleResponse;
import com.sugarfit.template.modules.example.model.ExampleRecord;
import com.sugarfit.template.modules.example.repository.ExampleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExampleServiceImplTest {

    @Mock
    private ExampleRepository exampleRepository;

    @InjectMocks
    private ExampleServiceImpl exampleService;

    @Test
    void process_shouldSaveAndReturnSuccessResponse() {
        UUID savedId = UUID.randomUUID();
        when(exampleRepository.save(any(ExampleRecord.class))).thenAnswer(invocation -> {
            ExampleRecord record = invocation.getArgument(0);
            record.setId(savedId);
            return record;
        });

        ExampleRequest request = new ExampleRequest("user-123", 42);
        ExampleResponse response = exampleService.process(request);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(savedId.toString(), response.getRequestId());
    }

    @Test
    void process_shouldPassCorrectEntityToRepository() {
        when(exampleRepository.save(any(ExampleRecord.class))).thenAnswer(invocation -> {
            ExampleRecord record = invocation.getArgument(0);
            record.setId(UUID.randomUUID());
            return record;
        });

        exampleService.process(new ExampleRequest("user-xyz", 99));

        ArgumentCaptor<ExampleRecord> captor = ArgumentCaptor.forClass(ExampleRecord.class);
        verify(exampleRepository).save(captor.capture());

        ExampleRecord savedEntity = captor.getValue();
        assertEquals("user-xyz", savedEntity.getUserId());
        assertEquals(99, savedEntity.getValue());
        assertEquals("SUCCESS", savedEntity.getStatus());
    }

    @Test
    void process_shouldCallRepositorySaveExactlyOnce() {
        when(exampleRepository.save(any(ExampleRecord.class))).thenAnswer(invocation -> {
            ExampleRecord record = invocation.getArgument(0);
            record.setId(UUID.randomUUID());
            return record;
        });

        exampleService.process(new ExampleRequest("u1", 1));

        verify(exampleRepository).save(any(ExampleRecord.class));
    }
}
