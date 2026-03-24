package com.sugarfit.template.modules.example.service.impl;

import com.sugarfit.template.modules.example.dto.request.ExampleRequest;
import com.sugarfit.template.modules.example.dto.response.ExampleResponse;
import com.sugarfit.template.modules.example.mapper.ExampleMapper;
import com.sugarfit.template.modules.example.model.ExampleRecord;
import com.sugarfit.template.modules.example.repository.ExampleRepository;
import com.sugarfit.template.modules.example.service.ExampleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExampleServiceImpl implements ExampleService {

    private final ExampleRepository exampleRepository;

    @Override
    @Transactional
    public ExampleResponse process(ExampleRequest request) {
        ExampleRecord record = ExampleMapper.toEntity(request);
        ExampleRecord saved = exampleRepository.save(record);
        return ExampleMapper.toResponse(saved);
    }
}
