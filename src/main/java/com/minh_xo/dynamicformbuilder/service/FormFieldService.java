package com.minh_xo.dynamicformbuilder.service;

import com.minh_xo.dynamicformbuilder.domain.entity.FormField;

import java.util.List;

public interface FormFieldService {

    List<FormField> getFieldsForForm(Long formId);

    FormField addField(Long formId, FormField field);

    FormField updateField(Long formId, Long fieldId, FormField field);
    void deleteField(Long formId, Long fieldId);
}

