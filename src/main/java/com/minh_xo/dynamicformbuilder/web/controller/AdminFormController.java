package com.minh_xo.dynamicformbuilder.web.controller;

import com.minh_xo.dynamicformbuilder.domain.entity.Form;
import com.minh_xo.dynamicformbuilder.domain.entity.FormField;
import com.minh_xo.dynamicformbuilder.service.FormService;
import com.minh_xo.dynamicformbuilder.web.dto.FormCreateRequest;
import com.minh_xo.dynamicformbuilder.web.dto.FormFieldRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/forms")
@RequiredArgsConstructor
public class AdminFormController {

	private final FormService formService;

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public Page<Form> getAllForms(Pageable pageable) {
		return formService.getAllForms(pageable);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Form> createForm(@Valid @RequestBody FormCreateRequest req) {
		Form form = Form.builder().title(req.getTitle()).description(req.getDescription()).build();
		Form created = formService.createForm(form);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Form> getFormWithFields(@PathVariable Long id) {
		Form form = formService.requireWithDetailsById(id);
		return ResponseEntity.ok(form);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> deleteForm(@PathVariable Long id) {
		formService.deleteForm(id);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/{id}/fields")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Form> addField(@PathVariable Long id, @Valid @RequestBody FormFieldRequest req) {
		FormField field = new FormField();
		field.setLabel(req.getLabel());
		field.setName(req.getName());
		field.setFieldType(req.getFieldType() == null ? null : com.minh_xo.dynamicformbuilder.domain.entity.FieldType.valueOf(req.getFieldType()));
		field.setRequired(Boolean.TRUE.equals(req.getIsRequired()));
		field.setFieldOrder(req.getFieldOrder());
		field.setOptions(req.getOptions());
		field.setValidationRules(req.getValidationRules());
		Form updated = formService.addField(id, field);
		return ResponseEntity.status(HttpStatus.CREATED).body(updated);
	}

	@PutMapping("/{id}/fields/{fid}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<FormField> updateField(@PathVariable Long id, @PathVariable Long fid, @Valid @RequestBody FormFieldRequest req) {
		FormField field = new FormField();
		field.setLabel(req.getLabel());
		field.setName(req.getName());
		field.setFieldType(req.getFieldType() == null ? null : com.minh_xo.dynamicformbuilder.domain.entity.FieldType.valueOf(req.getFieldType()));
		field.setRequired(Boolean.TRUE.equals(req.getIsRequired()));
		field.setFieldOrder(req.getFieldOrder());
		field.setOptions(req.getOptions());
		field.setValidationRules(req.getValidationRules());
		FormField updated = formService.updateField(id, fid, field);
		return ResponseEntity.ok(updated);
	}

	@DeleteMapping("{id}/fields/{fid}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity <Form> deleteField(@PathVariable Long id, @PathVariable Long fid) {
		formService.deleteField(id, fid);
		Form updated = formService.requireWithDetailsById(id);
		return ResponseEntity.status(HttpStatus.CREATED).body(updated);
	}
}


