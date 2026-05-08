package com.minh_xo.dynamicformbuilder.service.impl;

import com.minh_xo.dynamicformbuilder.domain.entity.Form;
import com.minh_xo.dynamicformbuilder.domain.entity.FormField;
import com.minh_xo.dynamicformbuilder.domain.entity.FieldType;
import com.minh_xo.dynamicformbuilder.exception.DuplicateFormFieldNameException;
import com.minh_xo.dynamicformbuilder.exception.FormValidationException;
import com.minh_xo.dynamicformbuilder.exception.ResourceNotFoundException;
import com.minh_xo.dynamicformbuilder.repository.FormRepository;
import com.minh_xo.dynamicformbuilder.repository.FormFieldRepository;
import com.minh_xo.dynamicformbuilder.service.FormFieldService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class FormFieldServiceImpl implements FormFieldService {

    private final FormRepository formRepository;
    private final FormFieldRepository formFieldRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FormField> getFieldsForForm(Long formId) {
        return formFieldRepository.findByFormIdOrderByFieldOrderAsc(formId);
    }

    @Override
    public FormField addField(Long formId, FormField field) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found: " + formId));

        validateFieldDefinition(field);

        if (formFieldRepository.existsByFormIdAndNameIgnoreCase(formId, field.getName())) {
            throw new DuplicateFormFieldNameException("Field name already exists within form: " + field.getName());
        }

        field.setId(null);
        field.setForm(form);
        return formFieldRepository.save(field);
    }

    @Override
    public void deleteField(Long formId, Long fieldId) {
        FormField existing = formFieldRepository.findByIdAndFormId(fieldId, formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form field not found: " + fieldId));
        formFieldRepository.delete(existing);
    }

    @Override
    public FormField updateField(Long formId, Long fieldId, FormField field) {
        FormField existing = formFieldRepository.findByIdAndFormId(fieldId, formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form field not found: " + fieldId));

        if (field.getName() != null &&
                !field.getName().equalsIgnoreCase(existing.getName()) &&
                formFieldRepository.existsByFormIdAndNameIgnoreCaseAndIdNot(formId, field.getName(), fieldId)) {
            throw new DuplicateFormFieldNameException("Field name already exists within form: " + field.getName());
        }

        existing.setLabel(field.getLabel() != null ? field.getLabel() : existing.getLabel());
        existing.setName(field.getName() != null ? field.getName() : existing.getName());
        existing.setFieldType(field.getFieldType() != null ? field.getFieldType() : existing.getFieldType());
        existing.setRequired(field.isRequired());
        existing.setFieldOrder(field.getFieldOrder() != null ? field.getFieldOrder() : existing.getFieldOrder());
        if (field.getOptions() != null) {
            existing.setOptions(field.getOptions());
        }
        if (field.getValidationRules() != null) {
            existing.setValidationRules(field.getValidationRules());
        }

        validateFieldDefinition(existing);

        return formFieldRepository.save(existing);
    }

    private void validateFieldDefinition(FormField field) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (field.getLabel() == null || field.getLabel().isBlank()) {
            errors.put("label", "Label is required");
        }
        if (field.getName() == null || field.getName().isBlank()) {
            errors.put("name", "Name is required");
        }
        if (field.getFieldType() == null) {
            errors.put("fieldType", "Field type is required");
        }
        if (field.getFieldOrder() != null && field.getFieldOrder() < 0) {
            errors.put("fieldOrder", "Field order must be non-negative");
        }
        if (field.getFieldType() == FieldType.SELECT && (field.getOptions() == null || field.getOptions().isEmpty())) {
            errors.put("options", "SELECT fields must declare at least one option");
        }

        if (!errors.isEmpty()) {
            throw new FormValidationException("Form field configuration is invalid", errors);
        }
    }
}




