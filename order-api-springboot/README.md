# Order Management API

Spring Boot order practice project covering customer/order mapping, enum status values, repository filtering, validation, and status transition rules.

## Run

```bash
mvn spring-boot:run
```

H2 console: `http://localhost:8080/h2-console`

JDBC URL: `jdbc:h2:mem:orderdb`

## Endpoints

```text
POST   /orders
GET    /orders/{id}
GET    /orders?status=SHIPPED
PUT    /orders/{id}/status
GET    /orders?page=0&size=10&sort=itemName,asc
GET    /orders?status=SHIPPED&page=0&size=10&sort=id,asc
```

List endpoints return stable paged JSON with `content` and `page` metadata.
The maximum page size is capped at `100`.

## Sample Requests

```json
{
  "customerName": "Maya Chen",
  "customerEmail": "maya@example.com",
  "itemName": "Laptop",
  "quantity": 2
}
```

```json
{
  "status": "SHIPPED"
}
```

Allowed status flow: `CREATED -> SHIPPED -> DELIVERED`.

## Verify

```bash
mvn test
```
