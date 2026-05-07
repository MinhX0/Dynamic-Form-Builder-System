package com.minh_xo.dynamicformbuilder.service.impl;

import com.minh_xo.dynamicformbuilder.domain.entity.Form;
import com.minh_xo.dynamicformbuilder.domain.entity.FormSubmission;
import com.minh_xo.dynamicformbuilder.domain.entity.User;
import com.minh_xo.dynamicformbuilder.exception.ResourceNotFoundException;
import com.minh_xo.dynamicformbuilder.repository.FormRepository;
import com.minh_xo.dynamicformbuilder.repository.FormSubmissionRepository;
import com.minh_xo.dynamicformbuilder.service.FormSubmissionService;
import com.minh_xo.dynamicformbuilder.service.FormValidationService;
import com.minh_xo.dynamicformbuilder.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class FormSubmissionServiceImpl implements FormSubmissionService {

    private final FormRepository formRepository;
    private final FormSubmissionRepository formSubmissionRepository;
    private final UserService userService;
    private final FormValidationService formValidationService;

    @Override
    public FormSubmission submit(Long formId, String username, Map<String, Object> submittedData) {
        Form form = formRepository.findWithDetailsById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found: " + formId));
        User user = userService.requireByUsername(username);
        Map<String, Object> normalizedData = submittedData == null ? Map.of() : submittedData;

        formValidationService.validateSubmission(form.getFields(), normalizedData);

        FormSubmission submission = FormSubmission.builder()
                .form(form)
                .user(user)
                .submittedData(normalizedData)
                .build();

        return formSubmissionRepository.save(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormSubmission> getMySubmissions(String username) {
        return formSubmissionRepository.findByUserUsernameOrderBySubmittedAtDesc(username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormSubmission> getSubmissionsForForm(Long formId) {
        return formSubmissionRepository.findByFormIdOrderBySubmittedAtDesc(formId);
    }
}


