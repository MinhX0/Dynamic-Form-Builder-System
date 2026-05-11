# Dynamic Form Builder

A Spring Boot 3.x REST API service for creating dynamic forms, managing fields, and collecting JSON-based submissions with validation.

**Live Docs:** Access Swagger UI at `http://localhost:8080/swagger-ui/index.html` after starting the app.

---

## Quick Start

### Prerequisites

- **Java 21** — [Download JDK 21](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html)
- **MySQL 8+** — [Download MySQL](https://dev.mysql.com/downloads/mysql/)
- **Git** — [Download Git](https://git-scm.com/)

### Setup & Run

#### 1. Clone the repository
```bash
git clone <your-repo-url>
cd "Dynamic Form Builder"
```

#### 2. Create MySQL database
```sql
mysql -u root -p
```
Then in MySQL CLI:
```sql
CREATE DATABASE db_test_app;
EXIT;
```

#### 3. Import the database schema
```bash
mysql -u root -p db_test_app < DbSchema.sql
```
When prompted, enter your MySQL root password.

#### 4. Configure the app (optional)

By default, the app connects to `localhost:3306/db_test_app` with user `root` and no password.

If your MySQL is configured differently, set environment variables before running:

**Linux/macOS:**
```bash
export DB_URL=jdbc:mysql://localhost:3306/db_test_app
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

**Windows PowerShell:**
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/db_test_app"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_password"
```

Or edit `src/main/resources/application.yaml` directly.

#### 5. Start the application
```bash
./mvnw spring-boot:run
```

**On Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

#### 6. Verify it's running

Open your browser:
```
http://localhost:8080/swagger-ui/index.html
```

You should see the Swagger UI with all API endpoints.

---

## Testing the API

### Default Credentials

The app includes two in-memory users for testing:

| Username | Password | Role |
|---|---|---|
| `admin` | `admin` | ROLE_ADMIN |
| `alice.employee` | `password` | ROLE_EMPLOYEE |

### Using Swagger UI

1. Click **"Authorize"** button (top-right)
2. Select **"Basic"** authentication
3. Enter username and password
4. Click **"Authorize"**
5. Now try any endpoint from the list

### Example: Create a form (curl)

```bash
curl -u admin:admin -X POST http://localhost:8080/api/forms \
  -H "Content-Type: application/json" \
  -d '{"title":"New Hire Onboarding","description":"Collect basic new-hire info"}'
```

### Run unit tests

```bash
./mvnw test
```

---

## What This API Does

### Admin Endpoints
- `GET /api/forms` — List all forms (paginated)
- `POST /api/forms` — Create a new form
- `GET /api/forms/{id}` — Get form with all fields
- `DELETE /api/forms/{id}` — Delete a form
- `POST /api/forms/{id}/fields` — Add a field to a form
- `PUT /api/forms/{id}/fields/{fid}` — Update a field
- `DELETE /api/forms/{id}/fields/{fid}` — Remove a field

### Employee/Public Endpoints
- `GET /api/forms/active` — List active forms for submission
- `POST /api/forms/{id}/submit` — Submit a form with JSON data
- `GET /api/submissions` — View your own submissions

---

## Database Schema

The project includes a MySQL schema in `DbSchema.sql` that creates:

- `users` — Admin and employee accounts
- `forms` — Form metadata (title, description, active status)
- `form_fields` — Field definitions with types and validation rules
- `form_submissions` — Submitted data stored as JSON

See `DbSchema.sql` for full schema details.

---

## Validation Rules

When submitting a form, the service validates against field definitions:

| Field Type | Validation |
|---|---|
| `TEXT` | Checks `validationRules.max_length` |
| `NUMBER` | Checks `validationRules.min` and `validationRules.max` |
| `DATE` | Checks `validationRules.no_past` for future dates |
| `COLOR` | Must match hex format `#RRGGBB` |
| `SELECT` | Value must exist in field `options` list |

Required fields must be present (not null) in the submission.

---

## Project Structure

```
src/main/java/com/minh_xo/dynamicformbuilder/
├── domain/entity/          # JPA entities (User, Form, FormField, FormSubmission)
├── repository/             # Spring Data repositories
├── service/                # Business logic and validation
├── web/
│   ├── controller/         # REST endpoints
│   ├── dto/                # Request/response DTOs
│   └── error/              # Global exception handling
├── config/                 # Security and app configuration
└── DynamicFormBuilderApplication.java
```

---

## Authentication & Security

- **Method:** HTTP Basic Auth
- **In Production:** Consider using JWT tokens instead
- **Protected Endpoints:** All `/api/forms` endpoints require authentication
- **Admin Endpoints:** Require `ROLE_ADMIN` to access
- **Employee Endpoints:** Any authenticated user can access

See `src/main/java/.../config/SecurityConfig.java` for details.

---

## Configuration

### Environment Variables

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/db_test_app` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | MySQL user |
| `DB_PASSWORD` | (empty) | MySQL password |
| `APP_PORT` | `8080` | Application port |

### Application Properties

Edit `src/main/resources/application.yaml` to customize settings like Hibernate logging, pagination defaults, etc.

---

## Troubleshooting

### "Connection refused" error

**Problem:** Can't connect to MySQL.

**Solution:**
- Ensure MySQL is running: `mysql -u root -p -e "SELECT 1;"`
- Check DB name exists: `mysql -u root -p -e "SHOW DATABASES;"`
- Verify credentials in `application.yaml` or environment variables

### "No database selected" error

**Problem:** Schema not created.

**Solution:**
- Run: `mysql -u root -p db_test_app < DbSchema.sql`
- Verify tables exist: `mysql -u root -p db_test_app -e "SHOW TABLES;"`

### Swagger UI not loading

**Problem:** Visit `http://localhost:8080/swagger-ui/index.html` and get 404.

**Solution:**
- Ensure app started successfully (check console for errors)
- Try: `http://localhost:8080/swagger-ui.html`
- Check that port 8080 is not in use

### Tests fail

**Problem:** Unit tests fail.

**Solution:**
- Ensure Java 21 is set: `java -version`
- Clean build: `./mvnw clean test`

---

## Contributing

1. Clone the repo
2. Follow the setup steps above
3. Make changes
4. Run tests: `./mvnw test`
5. Submit a pull request

---

## Technical Stack

- **Java 21**
- **Spring Boot 4.0.6**
- **Spring Security** (HTTP Basic Auth)
- **Spring Data JPA** with Hibernate 6
- **MySQL 8+** with JSON support
- **Springdoc OpenAPI** (Swagger UI)
- **Lombok** (reduces boilerplate)

---

## Notes

- The API returns JPA entities directly (not DTOs) — consider mapping to DTOs in production for safer API contracts.
- Swagger UI is available at `/swagger-ui/` without authentication.
- For production, replace HTTP Basic Auth with JWT.

---

## See Also

- `.agent/InitialState.md` — Project requirements and specification
- `.agent/SwaggerUISetup.md` — Swagger UI setup details
- `DbSchema.sql` — Full database schema

---

# Detailed API Reference

## Authentication

All endpoints require HTTP Basic Auth except Swagger UI.

**Example:**
```bash
curl -u admin:admin http://localhost:8080/api/forms
```

---

## 1) Admin Form Management

### `GET /api/forms` — List all forms

**Auth:** `ROLE_ADMIN`

**Query parameters:**
| Parameter | Type | Default | Description |
|---|---|---|---|
| `page` | integer | 0 | Page index (zero-based) |
| `size` | integer | 20 | Records per page |
| `sort` | string | – | Sort field, e.g., `title,asc` |

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "New Hire Onboarding",
      "description": "Collect basic new-hire info",
      "isActive": true,
      "createdAt": "2026-05-07T12:00:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "number": 0,
  "size": 20
}
```

---

### `POST /api/forms` — Create form

**Auth:** `ROLE_ADMIN`

**Request body:**
```json
{
  "title": "New Hire Onboarding",
  "description": "Collect basic new-hire info"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "title": "New Hire Onboarding",
  "description": "Collect basic new-hire info",
  "isActive": true,
  "createdAt": "2026-05-07T12:00:00"
}
```

---

### `GET /api/forms/{id}` — Get form with fields

**Auth:** `ROLE_ADMIN`

**Path params:** `id` = Form ID

**Response:**
```json
{
  "id": 1,
  "title": "New Hire Onboarding",
  "description": "Collect basic new-hire info",
  "isActive": true,
  "createdAt": "2026-05-07T12:00:00",
  "fields": [
    {
      "id": 1,
      "label": "Full name",
      "name": "full_name",
      "fieldType": "TEXT",
      "isRequired": true,
      "fieldOrder": 1,
      "validationRules": { "max_length": 200 }
    }
  ]
}
```

---

### `DELETE /api/forms/{id}` — Delete form

**Auth:** `ROLE_ADMIN`

**Response:** `200 OK` (empty body)

---

### `POST /api/forms/{id}/fields` — Add field

**Auth:** `ROLE_ADMIN`

**Path params:** `id` = Form ID

**Request body:**
```json
{
  "label": "Full name",
  "name": "full_name",
  "fieldType": "TEXT",
  "isRequired": true,
  "fieldOrder": 1,
  "validationRules": { "max_length": 200 }
}
```

**Important:** `name` must be unique within the form.

**Response:** `201 Created` with updated Form

---

### `PUT /api/forms/{id}/fields/{fid}` — Update field

**Auth:** `ROLE_ADMIN`

**Path params:** `id` = Form ID, `fid` = Field ID

**Request body:** Same as POST

**Response:** `200 OK` with FormField

---

### `DELETE /api/forms/{id}/fields/{fid}` — Delete field

**Auth:** `ROLE_ADMIN`

**Response:** Updated Form with field removed

---

## 2) Employee / Public Form Flow

### `GET /api/forms/active` — List active forms

**Auth:** Any authenticated user

**Response:**
```json
[
  {
    "id": 1,
    "title": "New Hire Onboarding",
    "description": "Collect basic new-hire info",
    "isActive": true,
    "fields": [...]
  }
]
```

---

### `POST /api/forms/{id}/submit` — Submit form

**Auth:** Any authenticated user

**Path params:** `id` = Form ID

**Request body:** Dynamic JSON matching field names
```json
{
  "full_name": "Alice Example",
  "age": 29,
  "start_date": "2026-06-01",
  "favorite_color": "#1A2b3C",
  "department": "engineering"
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "formId": 1,
  "userId": 2,
  "submittedData": {
    "full_name": "Alice Example",
    "age": 29
  },
  "submittedAt": "2026-05-11T12:00:00"
}
```

**On validation error:** `400 Bad Request`
```json
{
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Input does not meet field constraints",
  "errors": {
    "full_name": "Field is required"
  }
}
```

---

### `GET /api/submissions` — Get my submissions

**Auth:** Any authenticated user

**Response:**
```json
[
  {
    "id": 1,
    "formId": 1,
    "userId": 2,
    "submittedData": { ... },
    "submittedAt": "2026-05-11T12:00:00"
  }
]
```

---

## License

MIT

---

**Last Updated:** May 2026

