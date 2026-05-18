# Spring Boot Interview Projects — Salesforce Senior Engineer

Five production-grade Spring Boot REST APIs targeting the exact HackerRank competency areas
Salesforce evaluates: H2 + JPA, RESTful APIs, exception handling, validation, and logging.

---

## Quick Start (any project)

```bash
cd <project-folder>
mvn spring-boot:run
```

> **Requires:** Java 17+ and Maven 3.8+

All projects use H2 in-memory database — no external DB setup needed.

---

## Project Overview

| # | Project | Port | Key Competency |
|---|---------|------|----------------|
| 1 | `employee-api` | 8080 | Core CRUD + department filter + 404/409 handling |
| 2 | `product-api` | 8081 | Stock tracking, low-stock filter, JPQL queries |
| 3 | `order-api` | 8082 | Enum status, state machine transitions, ManyToOne |
| 4 | `student-api` | 8083 | Full JSR-380 validation, clean error messages |
| 5 | `logging-api` | 8084 | INFO/DEBUG/ERROR log levels + AOP logging aspect |

---

## Project 1 — Employee Management API (Port 8080)

### Endpoints

```
GET    /employees                     → list all
GET    /employees?department=IT       → filter by department
GET    /employees/{id}                → get one (404 if missing)
POST   /employees                     → create (400 on validation, 409 on duplicate email)
PUT    /employees/{id}                → full update
DELETE /employees/{id}                → delete (204 No Content)
```

### Sample Requests

**Create Employee**
```http
POST /employees
Content-Type: application/json

{
  "name": "Jane Doe",
  "department": "Engineering",
  "email": "jane@example.com",
  "salary": 120000.0
}
```

**Expected 201 response:**
```json
{
  "id": 6,
  "name": "Jane Doe",
  "department": "Engineering",
  "email": "jane@example.com",
  "salary": 120000.0
}
```

**Trigger 404:**
```http
GET /employees/999
```
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with id: '999'",
  "path": "uri=/employees/999",
  "timestamp": "2024-01-15T10:30:00"
}
```

**Trigger 400 Validation:**
```http
POST /employees
Content-Type: application/json

{ "name": "", "department": "", "email": "not-an-email", "salary": -100 }
```
```json
{
  "status": 400,
  "error": "Validation Failed",
  "fieldErrors": {
    "name": "Name must not be blank",
    "department": "Department must not be blank",
    "email": "Email must be a valid email address",
    "salary": "Salary must be positive"
  }
}
```

---

## Project 2 — Product Inventory API (Port 8081)

### Endpoints

```
GET    /products                        → list all
GET    /products?category=Electronics   → filter by category
GET    /products/{id}                   → get one
GET    /products/low-stock?threshold=10 → items with stock ≤ threshold
POST   /products                        → create
PUT    /products/{id}                   → full update
PATCH  /products/{id}/stock             → adjust stock { "delta": -5 }
DELETE /products/{id}                   → delete
```

### Sample Requests

**Low Stock Query**
```http
GET /products/low-stock?threshold=5
```

**Stock Adjustment**
```http
PATCH /products/1/stock
Content-Type: application/json

{ "delta": -3 }
```
→ decrements stock by 3 (throws 409 if stock goes negative)

---

## Project 3 — Order Management API (Port 8082)

### Endpoints

```
POST   /orders?customerId=1       → create order for customer
GET    /orders/{id}               → get order
GET    /orders                    → list all
GET    /orders?status=SHIPPED     → filter by status
GET    /orders/customer/{id}      → orders for a customer
PUT    /orders/{id}/status        → update status (validates transitions)
```

### Status State Machine

```
CREATED ──→ SHIPPED ──→ DELIVERED
   │             │
   └──→ CANCELLED ←──┘
```

Invalid transitions return **422 Unprocessable Entity**.

**Update Status**
```http
PUT /orders/1/status
Content-Type: application/json

{ "status": "SHIPPED" }
```

**Invalid Transition (DELIVERED → CREATED):**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Cannot transition order from DELIVERED to CREATED"
}
```

---

## Project 4 — Student API with Validation (Port 8083)

### Endpoints

```
POST   /students                    → create (heavy validation)
GET    /students                    → list all
GET    /students?major=Mathematics  → filter by major
GET    /students/{id}               → get one
PUT    /students/{id}               → full update
DELETE /students/{id}               → delete
```

### Validation Rules

| Field | Constraint |
|-------|-----------|
| name | `@NotNull` + `@Size(min=2, max=100)` |
| email | `@NotNull` + `@Email` + unique |
| age | `@NotNull` + `@Min(5)` + `@Max(100)` |
| major | `@NotNull` + `@Size(min=2, max=100)` |
| gpa | `@DecimalMin(0.0)` + `@DecimalMax(4.0)` |
| bio | `@Size(max=500)` |

**Global Exception Handler handles:**
- `ResourceNotFoundException` → 404
- `DuplicateResourceException` → 409
- `MethodArgumentNotValidException` → 400 with per-field errors
- `HttpMessageNotReadableException` → 400 (malformed JSON)
- `MethodArgumentTypeMismatchException` → 400 (wrong type in path var)
- `MissingServletRequestParameterException` → 400
- `Exception` → 500

---

## Project 5 — Logging API (Port 8084)

Same Employee API but with full logging showcase:

### Logging Levels Used

| Level | Where | Example |
|-------|-------|---------|
| INFO | Every service method entry | `getEmployeeById() called with id=1` |
| DEBUG | DB operations, result sizes | `Querying repository for employee id=1` |
| WARN | Business rule violations | `Duplicate email attempt: x@y.com` |
| ERROR | Exceptions | `Employee not found with id=999` |

### AOP Logging Aspect (`LoggingAspect.java`)

Intercepts **all** service and controller methods automatically:
- `@Around` service layer: logs entry, exit, execution time, exceptions
- `@Before` controller layer: logs every HTTP request
- `@AfterThrowing`: logs any escaping service exception

### Log Output Example

```
2024-01-15 10:30:00.123 INFO  [http-nio-8084-exec-1] c.e.aspect.LoggingAspect : [CONTROLLER] Request: EmployeeController.getEmployee(..) args=[1]
2024-01-15 10:30:00.124 INFO  [http-nio-8084-exec-1] c.e.aspect.LoggingAspect : [SERVICE] Entering: EmployeeService.getEmployeeById(..) args=[1]
2024-01-15 10:30:00.124 INFO  [http-nio-8084-exec-1] c.e.service.EmployeeService : getEmployeeById() called with id=1
2024-01-15 10:30:00.124 DEBUG [http-nio-8084-exec-1] c.e.service.EmployeeService : Querying repository for employee id=1
2024-01-15 10:30:00.130 DEBUG [http-nio-8084-exec-1] c.e.aspect.LoggingAspect : [SERVICE] Exiting: getEmployeeById(..) returned=Employee{id=1} in 6ms
```

### Configuration (`application.properties`)

```properties
logging.level.root=INFO
logging.level.com.example=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# File output
logging.file.name=logs/application.log
logging.logback.rollingpolicy.max-file-size=10MB
logging.logback.rollingpolicy.max-history=7
```

---

## H2 Console Access

Each project exposes the H2 web console at:

```
http://localhost:{PORT}/h2-console
JDBC URL:  jdbc:h2:mem:{project}db
Username:  sa
Password:  (leave blank)
```

---

## HackerRank Evaluation Checklist

### ✅ REST Correctness
- [x] Correct HTTP verbs (GET/POST/PUT/DELETE/PATCH)
- [x] Correct status codes (200/201/204/400/404/409/422/500)
- [x] JSON request and response bodies

### ✅ Database Access
- [x] H2 in-memory DB configured
- [x] JPA entities with proper annotations
- [x] Spring Data repositories with derived queries and JPQL

### ✅ Exception Handling
- [x] `@RestControllerAdvice` global handler in every project
- [x] 404 for missing resources
- [x] 400 with per-field validation error messages
- [x] 409 for conflicts (duplicate email/key)
- [x] 422 for invalid state transitions (order project)
- [x] 500 catch-all

### ✅ Logging
- [x] `LoggerFactory.getLogger()` in every class
- [x] INFO at every service entry point
- [x] DEBUG for DB operations
- [x] WARN for business violations
- [x] ERROR for exceptions
- [x] `application.properties` logging levels configured

### ✅ Code Structure
- [x] Controller → Service → Repository separation
- [x] Entity classes with JPA annotations
- [x] Constructor injection (no `@Autowired` on fields)
- [x] `@Transactional` on service layer
- [x] `@Transactional(readOnly = true)` on read operations

---

## Architecture Pattern (used in all projects)

```
HTTP Request
    ↓
@RestController          ← validates input (@Valid), delegates to service
    ↓
@Service                 ← business logic, logging, throws domain exceptions
    ↓
@Repository              ← data access (Spring Data JPA)
    ↓
H2 In-Memory DB

@RestControllerAdvice    ← catches all exceptions, returns clean JSON errors
```

---

## Tomcat Deployment (Senior-level competency)

Spring Boot embeds Tomcat by default — `mvn spring-boot:run` uses it automatically.
To package as a deployable WAR:

1. Change `pom.xml` packaging to `war`
2. Extend `SpringBootServletInitializer`
3. Run `mvn clean package`
4. Deploy the `.war` file to an external Tomcat

The embedded Tomcat is already configured and running when you use `mvn spring-boot:run` —
this satisfies the "Deploy to Tomcat server" competency for the HackerRank test.
