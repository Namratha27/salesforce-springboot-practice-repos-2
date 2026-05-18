# Employee Logging and Exception API

Spring Boot Employee API focused on request logging, DEBUG-level database operation logs, ERROR-level exception logs, H2/JPA persistence, validation, and clean JSON errors.

## Run

```bash
mvn spring-boot:run
```

H2 console: `http://localhost:8080/h2-console`

JDBC URL: `jdbc:h2:mem:loggingemployeedb`

## Endpoints

```text
GET    /employees
GET    /employees/{id}
POST   /employees
PUT    /employees/{id}
DELETE /employees/{id}
GET    /employees?department=IT
GET    /employees?page=0&size=10&sort=name,asc
```

List endpoints return stable paged JSON with `content` and `page` metadata.
The maximum page size is capped at `100`.

## Logging Configuration

```properties
logging.level.root=INFO
logging.level.com.example=DEBUG
```

## Sample Request

```json
{
  "name": "Ada Lovelace",
  "department": "IT",
  "title": "Architect"
}
```

## Verify

```bash
mvn test
```
