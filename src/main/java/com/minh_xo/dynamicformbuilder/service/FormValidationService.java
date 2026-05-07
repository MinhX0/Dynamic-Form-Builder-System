package com.minh_xo.dynamicformbuilder.service;

import com.minh_xo.dynamicformbuilder.domain.entity.FormField;

import java.util.List;
import java.util.Map;

public interface FormValidationService {

    void validateSubmission(List<FormField> fields, Map<String, Object> submittedData);
}

