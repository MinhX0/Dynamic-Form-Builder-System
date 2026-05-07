package com.minh_xo.dynamicformbuilder.service;

import com.minh_xo.dynamicformbuilder.domain.entity.FormSubmission;

import java.util.List;
import java.util.Map;

public interface FormSubmissionService {

    FormSubmission submit(Long formId, String username, Map<String, Object> submittedData);

    List<FormSubmission> getMySubmissions(String username);

    List<FormSubmission> getSubmissionsForForm(Long formId);
}

