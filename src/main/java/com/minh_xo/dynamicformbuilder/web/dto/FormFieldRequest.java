package com.minh_xo.dynamicformbuilder.web.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class FormFieldRequest {
    private String label;
    private String name;
    private String fieldType;
    private Boolean isRequired;
    private Integer fieldOrder;
    private List<String> options;
    private Map<String, Object> validationRules;
}

