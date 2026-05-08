package com.minh_xo.dynamicformbuilder.service.impl;

import com.minh_xo.dynamicformbuilder.domain.entity.Form;
import com.minh_xo.dynamicformbuilder.domain.entity.FormField;
import com.minh_xo.dynamicformbuilder.exception.ResourceNotFoundException;
import com.minh_xo.dynamicformbuilder.repository.FormRepository;
import com.minh_xo.dynamicformbuilder.service.FormFieldService;
import com.minh_xo.dynamicformbuilder.service.FormService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FormServiceImpl implements FormService {

    private final FormRepository formRepository;
    private final FormFieldService formFieldService;

    @Override
    @Transactional(readOnly = true)
    public Page<Form> getAllForms(Pageable pageable) {
        return formRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Form> getActiveForms() {
        return formRepository.findByIsActiveTrueOrderByCreatedAtAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Form requireById(Long id) {
        return formRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found: " + id));
    }

    @Override
    public void deleteForm(Long id) {
        formRepository.findById(id)
                .ifPresentOrElse(form -> {
                            formRepository.delete(form);
                            return;
                        },
                        () -> {
                            throw new ResourceNotFoundException("Form not found: " + id);
                        }
                );
    }

    @Override
    @Transactional(readOnly = true)
    public Form requireWithDetailsById(Long id) {
        return formRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found: " + id));
    }

    @Override
    public Form createForm(Form form) {
        form.setId(null);
        return formRepository.save(form);
    }

    @Override
    public Form addField(Long formId, FormField field) {
        formFieldService.addField(formId, field);
        return requireWithDetailsById(formId);
    }

    @Override
    public FormField updateField(Long formId, Long fieldId, FormField field) {
        return formFieldService.updateField(formId, fieldId, field);
    }

    @Override
    public Form deleteField(Long formId, Long fieldId) {
        formFieldService.deleteField(formId, fieldId);
        return requireWithDetailsById(formId);
    }

}


