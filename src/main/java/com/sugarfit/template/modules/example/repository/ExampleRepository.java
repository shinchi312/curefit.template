package com.sugarfit.template.modules.example.repository;

import com.sugarfit.template.modules.example.model.ExampleRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ExampleRepository extends JpaRepository<ExampleRecord, UUID> {
}
