CREATE TABLE roles (
                       id SERIAL PRIMARY KEY,
                       name VARCHAR(20) NOT NULL UNIQUE -- 'ROLE_ADMIN', 'ROLE_EMPLOYEE'
);

CREATE TABLE users (
                       id SERIAL PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       full_name VARCHAR(100),
                       email VARCHAR(100),
                       role_id INT REFERENCES roles(id),
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE forms (
                       id SERIAL PRIMARY KEY,
                       title VARCHAR(255) NOT NULL,
                       description TEXT,
                       created_by INT REFERENCES users(id), -- Admin tạo form
                       is_active BOOLEAN DEFAULT TRUE,      -- Để đóng/mở form
                       status ENUM('DRAFT', 'ACTIVE') DEFAULT 'DRAFT', -- Trạng thái form
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE form_fields (
                             id SERIAL PRIMARY KEY,
                             form_id INT REFERENCES forms(id) ON DELETE CASCADE,
                             field_label VARCHAR(255) NOT NULL,    -- Nhãn hiển thị (vd: "Số điện thoại")
                             field_name VARCHAR(100) NOT NULL,     -- Key trong JSON (vd: "phone_number")
                             field_type VARCHAR(50) NOT NULL,      -- TEXT, NUMBER, DATE, SELECT...
                             is_required BOOLEAN DEFAULT FALSE,
                             validation_rules JSONB,

                             display_order INT DEFAULT 0,          -- Thứ tự hiển thị trên UI
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);