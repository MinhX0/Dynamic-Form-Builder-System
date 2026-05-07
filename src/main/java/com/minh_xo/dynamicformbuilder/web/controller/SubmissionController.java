package com.minh_xo.dynamicformbuilder.web.controller;

import com.minh_xo.dynamicformbuilder.domain.entity.FormSubmission;
import com.minh_xo.dynamicformbuilder.service.FormSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final FormSubmissionService submissionService;

    @GetMapping
    public ResponseEntity<List<FormSubmission>> getMySubmissions() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : null;
        List<FormSubmission> list = submissionService.getMySubmissions(username);
        return ResponseEntity.ok(list);
    }
}

