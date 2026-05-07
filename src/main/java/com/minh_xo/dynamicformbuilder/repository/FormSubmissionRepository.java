package com.minh_xo.dynamicformbuilder.repository;

import com.minh_xo.dynamicformbuilder.domain.entity.FormSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormSubmissionRepository extends JpaRepository<FormSubmission, Long> {

    List<FormSubmission> findByUserUsernameOrderBySubmittedAtDesc(String username);

    List<FormSubmission> findByUserIdOrderBySubmittedAtDesc(Long userId);

    List<FormSubmission> findByFormIdOrderBySubmittedAtDesc(Long formId);
}

