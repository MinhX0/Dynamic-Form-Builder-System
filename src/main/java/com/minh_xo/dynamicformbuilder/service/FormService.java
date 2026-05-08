package com.minh_xo.dynamicformbuilder.service;

import com.minh_xo.dynamicformbuilder.domain.entity.Form;
import com.minh_xo.dynamicformbuilder.domain.entity.FormField;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FormService {

    Page<Form> getAllForms(Pageable pageable);

    List<Form> getActiveForms();

    Form requireById(Long id);

    Form requireWithDetailsById(Long id);

    Form createForm(Form form);

    void deleteForm(Long id);

    Form addField(Long formId, FormField field);

    FormField updateField(Long formId, Long fieldId, FormField field);

    Form deleteField(Long formId, Long fieldId);
}

