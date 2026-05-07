package com.minh_xo.dynamicformbuilder.exception;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
public class FormValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public FormValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

}

