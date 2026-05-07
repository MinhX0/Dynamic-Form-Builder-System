package com.minh_xo.dynamicformbuilder.web.controller;

import com.minh_xo.dynamicformbuilder.domain.entity.Form;
import com.minh_xo.dynamicformbuilder.domain.entity.FormSubmission;
import com.minh_xo.dynamicformbuilder.service.FormService;
import com.minh_xo.dynamicformbuilder.service.FormSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/forms")
@RequiredArgsConstructor
public class PublicFormController {

    private final FormService formService;
    private final FormSubmissionService submissionService;

    @GetMapping("/active")
    public List<Form> getActiveForms() {
        return formService.getActiveForms();
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<FormSubmission> submitForm(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : null;
        FormSubmission created = submissionService.submit(id, username, payload);
        return ResponseEntity.ok(created);
    }
}

