package com.sugarfit.template.modules.example.repository;

import com.sugarfit.template.common.config.JpaConfig;
import com.sugarfit.template.modules.example.model.ExampleRecord;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import(JpaConfig.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ExampleRepositoryTest {

    private final ExampleRepository exampleRepository;

    @Test
    void save_shouldPersistAndGenerateUUID() {
        ExampleRecord record = ExampleRecord.builder()
                .userId("user-1")
                .value(42)
                .status("SUCCESS")
                .build();

        ExampleRecord saved = exampleRepository.save(record);

        assertNotNull(saved.getId(), "UUID should be auto-generated");
    }

    @Test
    void save_shouldPopulateCreatedAtAuditField() {
        ExampleRecord record = ExampleRecord.builder()
                .userId("user-2")
                .value(10)
                .status("SUCCESS")
                .build();

        ExampleRecord saved = exampleRepository.save(record);

        assertNotNull(saved.getCreatedAt(), "createdAt should be populated by JPA auditing");
    }

    @Test
    void findById_shouldRetrieveSavedRecord() {
        ExampleRecord record = ExampleRecord.builder()
                .userId("user-3")
                .value(77)
                .status("SUCCESS")
                .build();
        ExampleRecord saved = exampleRepository.save(record);

        Optional<ExampleRecord> found = exampleRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("user-3", found.get().getUserId());
        assertEquals(77, found.get().getValue());
        assertEquals("SUCCESS", found.get().getStatus());
    }
}
