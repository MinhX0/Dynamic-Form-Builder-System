package com.minh_xo.dynamicformbuilder.repository;

import com.minh_xo.dynamicformbuilder.domain.entity.Form;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FormRepository extends JpaRepository<Form, Long> {

    List<Form> findByIsActiveTrueOrderByCreatedAtAsc();

    @EntityGraph(attributePaths = {"createdBy", "fields"})
    @Query("select f from Form f where f.id = :id")
    Optional<Form> findWithDetailsById(@Param("id") Long id);
}


