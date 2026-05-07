package com.minh_xo.dynamicformbuilder.service.impl;

import com.minh_xo.dynamicformbuilder.domain.entity.FieldType;
import com.minh_xo.dynamicformbuilder.domain.entity.FormField;
import com.minh_xo.dynamicformbuilder.exception.FormValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormValidationServiceImplTest {

    private final FormValidationServiceImpl service = new FormValidationServiceImpl();

    @Test
    void validSubmissionPasses() {
        FormField textField = FormField.builder()
                .name("full_name")
                .fieldType(FieldType.TEXT)
                .required(true)
                .validationRules(Map.of("max_length", 20))
                .build();

        FormField numberField = FormField.builder()
                .name("age")
                .fieldType(FieldType.NUMBER)
                .required(true)
                .validationRules(Map.of("min", 18, "max", 99))
                .build();

        FormField selectField = FormField.builder()
                .name("department")
                .fieldType(FieldType.SELECT)
                .required(true)
                .options(List.of("engineering", "hr"))
                .build();

        assertDoesNotThrow(() -> service.validateSubmission(
                List.of(textField, numberField, selectField),
                Map.of("full_name", "Alice Example", "age", 29, "department", "engineering")
        ));
    }

    @Test
    void missingRequiredFieldProducesStructuredError() {
        FormField textField = FormField.builder()
                .name("full_name")
                .fieldType(FieldType.TEXT)
                .required(true)
                .build();

        FormValidationException exception = assertThrows(FormValidationException.class, () ->
                service.validateSubmission(List.of(textField), Map.of())
        );

        assertEquals("Field is required", exception.getErrors().get("full_name"));
    }

    @Test
    void invalidSelectValueProducesStructuredError() {
        FormField selectField = FormField.builder()
                .name("department")
                .fieldType(FieldType.SELECT)
                .required(true)
                .options(List.of("engineering", "hr"))
                .build();

        FormValidationException exception = assertThrows(FormValidationException.class, () ->
                service.validateSubmission(List.of(selectField), Map.of("department", "sales"))
        );

        assertEquals("Value must match one of the configured options", exception.getErrors().get("department"));
    }
}

