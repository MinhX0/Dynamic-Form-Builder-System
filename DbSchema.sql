-- MySQL-compatible Dynamic Form Builder schema
-- Note: This file targets MySQL 8+ (JSON, CHECK constraints supported in modern versions)

-- Users table
CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255),
  full_name VARCHAR(200),
  email VARCHAR(200),
  role ENUM('ROLE_ADMIN','ROLE_EMPLOYEE') NOT NULL DEFAULT 'ROLE_EMPLOYEE',
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Forms metadata
CREATE TABLE IF NOT EXISTS forms (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  description TEXT,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_by BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_forms_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE INDEX idx_forms_created_by ON forms(created_by);

-- Form fields definitions
CREATE TABLE IF NOT EXISTS form_fields (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  form_id BIGINT NOT NULL,
  label VARCHAR(255) NOT NULL,
  name VARCHAR(100) NOT NULL,
  field_type ENUM('TEXT','NUMBER','DATE','COLOR','SELECT') NOT NULL,
  is_required TINYINT(1) NOT NULL DEFAULT 0,
  field_order INT NOT NULL DEFAULT 0,
  options JSON,
  validation_rules JSON,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_form_field_name UNIQUE (form_id, name),
  CONSTRAINT fk_form_fields_form FOREIGN KEY (form_id) REFERENCES forms(id) ON DELETE CASCADE,
  CONSTRAINT chk_field_order_nonnegative CHECK (field_order >= 0),
  CONSTRAINT chk_validation_rules_object CHECK (validation_rules IS NULL OR JSON_TYPE(validation_rules) = 'OBJECT'),
  CONSTRAINT chk_options_array_for_select CHECK (
    field_type <> 'SELECT'
    OR (options IS NOT NULL AND JSON_TYPE(options) = 'ARRAY' AND JSON_LENGTH(options) > 0)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE INDEX idx_form_fields_form_order ON form_fields (form_id, field_order);
CREATE INDEX idx_form_fields_form ON form_fields (form_id);

-- Form submissions storing dynamic payloads in JSON
CREATE TABLE IF NOT EXISTS form_submissions (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  form_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  submitted_data JSON NOT NULL,
  submitted_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_submissions_form FOREIGN KEY (form_id) REFERENCES forms(id) ON DELETE CASCADE,
  CONSTRAINT fk_submissions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE INDEX idx_submissions_form ON form_submissions (form_id);
CREATE INDEX idx_submissions_user ON form_submissions (user_id);

-- Seed data (safe for fresh DB). MySQL JSON literals are plain strings.
-- Users
INSERT IGNORE INTO users (id, username, password, full_name, email, role)
VALUES
  (1, 'admin', NULL, 'System Admin', 'admin@example.com', 'ROLE_ADMIN'),
  (2, 'alice.employee', NULL, 'Alice Employee', 'alice@example.com', 'ROLE_EMPLOYEE');

-- Sample form
INSERT IGNORE INTO forms (id, title, description, is_active, created_by)
VALUES
  (1, 'New Hire Onboarding', 'Collect basic new-hire info', 1, 1);

-- Sample fields
INSERT IGNORE INTO form_fields (id, form_id, label, name, field_type, is_required, field_order, options, validation_rules)
VALUES
  (1, 1, 'Full name', 'full_name', 'TEXT', 1, 1, NULL, '{"max_length":200}'),
  (2, 1, 'Age', 'age', 'NUMBER', 1, 2, NULL, '{"min":18, "max":99}'),
  (3, 1, 'Start date', 'start_date', 'DATE', 1, 3, NULL, '{"no_past": true}'),
  (4, 1, 'Favorite color', 'favorite_color', 'COLOR', 0, 4, NULL, '{"color_regex":"^#([A-Fa-f0-9]{6})$"}'),
  (5, 1, 'Department', 'department', 'SELECT', 1, 5, '["engineering","hr","sales"]', NULL);

-- Sample submission
INSERT IGNORE INTO form_submissions (id, form_id, user_id, submitted_data)
VALUES
  (1, 1, 2, '{"full_name":"Alice Example","age":29,"start_date":"2026-06-01","favorite_color":"#1A2b3C","department":"engineering"}');
