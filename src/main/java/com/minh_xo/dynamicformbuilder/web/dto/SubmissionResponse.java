package com.minh_xo.dynamicformbuilder.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
public class SubmissionResponse {
    private Long id;
    private Long formId;
    private String username;
    private Map<String, Object> submittedData;
    private LocalDateTime submittedAt;
}

