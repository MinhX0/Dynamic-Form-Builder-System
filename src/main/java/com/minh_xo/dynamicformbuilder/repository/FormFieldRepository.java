package com.minh_xo.dynamicformbuilder.repository;

import com.minh_xo.dynamicformbuilder.domain.entity.FormField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FormFieldRepository extends JpaRepository<FormField, Long> {

    List<FormField> findByFormIdOrderByFieldOrderAsc(Long formId);

    Optional<FormField> findByIdAndFormId(Long id, Long formId);

    boolean existsByFormIdAndNameIgnoreCase(Long formId, String name);

    boolean existsByFormIdAndNameIgnoreCaseAndIdNot(Long formId, String name, Long id);
}

