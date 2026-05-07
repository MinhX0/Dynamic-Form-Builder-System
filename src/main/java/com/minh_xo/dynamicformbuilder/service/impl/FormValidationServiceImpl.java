package com.minh_xo.dynamicformbuilder.service.impl;

import com.minh_xo.dynamicformbuilder.domain.entity.FieldType;
import com.minh_xo.dynamicformbuilder.domain.entity.FormField;
import com.minh_xo.dynamicformbuilder.exception.FormValidationException;
import com.minh_xo.dynamicformbuilder.service.FormValidationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
public class FormValidationServiceImpl implements FormValidationService {

    private static final Pattern DEFAULT_COLOR_PATTERN = Pattern.compile("^#([A-Fa-f0-9]{6})$");

    @Override
    public void validateSubmission(List<FormField> fields, Map<String, Object> submittedData) {
        Map<String, String> errors = new LinkedHashMap<>();
        Map<String, Object> payload = submittedData == null ? Collections.emptyMap() : submittedData;

        if (fields == null) {
            throw new FormValidationException("Input does not meet field constraints", Map.of("form_fields", "No field definitions were provided"));
        }

        for (FormField field : fields) {
            Object value = payload.get(field.getName());
            if (isMissing(value)) {
                if (field.isRequired()) {
                    errors.put(field.getName(), "Field is required");
                }
                continue;
            }

            if (field.getFieldType() == null) {
                errors.put(field.getName(), "Field type is not configured");
                continue;
            }

            switch (field.getFieldType()) {
                case TEXT -> validateText(field, value, errors);
                case NUMBER -> validateNumber(field, value, errors);
                case DATE -> validateDate(field, value, errors);
                case COLOR -> validateColor(field, value, errors);
                case SELECT -> validateSelect(field, value, errors);
            }
        }

        if (!errors.isEmpty()) {
            throw new FormValidationException("Input does not meet field constraints", errors);
        }
    }

    private void validateText(FormField field, Object value, Map<String, String> errors) {
        String text = String.valueOf(value);
        Integer maxLength = asInteger(safeRules(field).get("max_length"));
        if (maxLength != null && text.length() > maxLength) {
            errors.put(field.getName(), "Text exceeds max_length of " + maxLength);
        }
    }

    private void validateNumber(FormField field, Object value, Map<String, String> errors) {
        Double numeric = asDouble(value, field.getName(), errors);
        if (numeric == null) {
            return;
        }

        Map<String, Object> rules = safeRules(field);
        Double min = asDouble(rules.get("min"));
        Double max = asDouble(rules.get("max"));
        if (min != null && numeric < min) {
            errors.put(field.getName(), "Number must be greater than or equal to " + min);
        }
        if (max != null && numeric > max) {
            errors.put(field.getName(), "Number must be less than or equal to " + max);
        }
    }

    private void validateDate(FormField field, Object value, Map<String, String> errors) {
        LocalDate date = asLocalDate(value, field.getName(), errors);
        if (date == null) {
            return;
        }

        Boolean noPast = asBoolean(safeRules(field).get("no_past"));
        if (Boolean.TRUE.equals(noPast) && date.isBefore(LocalDate.now())) {
            errors.put(field.getName(), "Date cannot be in the past");
        }
    }

    private void validateColor(FormField field, Object value, Map<String, String> errors) {
        String color = String.valueOf(value);
        String regex = Objects.toString(safeRules(field).get("color_regex"), DEFAULT_COLOR_PATTERN.pattern());
        if (!Pattern.compile(regex).matcher(color).matches()) {
            errors.put(field.getName(), "Color does not match required format");
        }
    }

    private void validateSelect(FormField field, Object value, Map<String, String> errors) {
        if (field.getOptions() == null || field.getOptions().isEmpty()) {
            errors.put(field.getName(), "SELECT field has no options configured");
            return;
        }

        String submitted = String.valueOf(value);
        boolean match = field.getOptions().stream().anyMatch(option -> Objects.equals(option, submitted));
        if (!match) {
            errors.put(field.getName(), "Value must match one of the configured options");
        }
    }

    private boolean isMissing(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String string) {
            return string.isBlank();
        }
        if (value instanceof Collection<?> collection) {
            return collection.isEmpty();
        }
        if (value instanceof Map<?, ?> map) {
            return map.isEmpty();
        }
        return false;
    }

    private Integer asInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Double asDouble(Object value, String fieldName, Map<String, String> errors) {
        if (value == null) {
            errors.put(fieldName, "Value must be numeric");
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException ex) {
            errors.put(fieldName, "Value must be numeric");
            return null;
        }
    }

    private Double asDouble(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private LocalDate asLocalDate(Object value, String fieldName, Map<String, String> errors) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        try {
            return LocalDate.parse(value.toString());
        } catch (Exception ex) {
            errors.put(fieldName, "Value must be a valid ISO local date (yyyy-MM-dd)");
            return null;
        }
    }

    private Boolean asBoolean(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        return Boolean.parseBoolean(value.toString());
    }

    private Map<String, Object> safeRules(FormField field) {
        return field.getValidationRules() == null ? Collections.emptyMap() : field.getValidationRules();
    }
}



