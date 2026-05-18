# Product Inventory API

Spring Boot inventory practice project covering H2/JPA persistence, service-layer business logic, derived repository queries, validation, and clean HTTP errors.

## Run

```bash
mvn spring-boot:run
```

H2 console: `http://localhost:8080/h2-console`

JDBC URL: `jdbc:h2:mem:productdb`

## Endpoints

```text
GET    /products
GET    /products/{id}
POST   /products
PUT    /products/{id}
DELETE /products/{id}
GET    /products/low-stock?threshold=10
GET    /products?page=0&size=10&sort=name,asc
GET    /products/low-stock?threshold=10&page=0&size=10&sort=stockQuantity,asc
```

List endpoints return stable paged JSON with `content` and `page` metadata.
The maximum page size is capped at `100`.

## Sample Request

```json
{
  "name": "Keyboard",
  "sku": "KEY-001",
  "stockQuantity": 12,
  "price": 49.99
}
```

## Verify

```bash
mvn test
```
