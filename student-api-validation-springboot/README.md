# Student API With Validation

Spring Boot validation-focused practice project with `@NotNull`, `@Size`, H2/JPA persistence, clean field-level validation errors, and a global exception handler.

## Run

```bash
mvn spring-boot:run
```

H2 console: `http://localhost:8080/h2-console`

JDBC URL: `jdbc:h2:mem:studentdb`

## Endpoints

```text
POST   /students
GET    /students
GET    /students/{id}
GET    /students?page=0&size=10&sort=lastName,asc
```

List endpoints return stable paged JSON with `content` and `page` metadata.
The maximum page size is capped at `100`.

## Sample Request

```json
{
  "firstName": "Ada",
  "lastName": "Lovelace",
  "email": "ada@example.com",
  "course": "Algorithms"
}
```

## Verify

```bash
mvn test
```
