# Employee Management REST API

Spring Boot CRUD practice project for the HackerRank/Salesforce pattern: REST API, H2, JPA, validation, exception handling, and service logging.

## Run

```bash
mvn spring-boot:run
```

H2 console: `http://localhost:8080/h2-console`

JDBC URL: `jdbc:h2:mem:employeedb`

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
