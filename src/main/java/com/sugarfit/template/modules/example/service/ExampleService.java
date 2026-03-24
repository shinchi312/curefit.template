package com.sugarfit.template.modules.example.service;

import com.sugarfit.template.modules.example.dto.request.ExampleRequest;
import com.sugarfit.template.modules.example.dto.response.ExampleResponse;

public interface ExampleService {

    ExampleResponse process(ExampleRequest request);
}
