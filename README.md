# Franchise API - Reactive Backend Technical Test

Reactive backend built with Java 17, Spring Boot 3, WebFlux, and Reactive MongoDB to manage franchises, branches, and products.

## Architecture

Clean layered architecture:

- `controller`: reactive REST endpoints
- `service`: business rules and domain operations
- `repository`: reactive Mongo persistence
- `model`: embedded Mongo documents
- `dto`: immutable request/response records
- `mapper`: document-to-dto transformation
- `exception`: domain errors and global handler
- `config`: OpenAPI configuration

MongoDB uses an **embedded model**: one franchise document includes branches and products.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring WebFlux
- Spring Data Reactive MongoDB
- Bean Validation
- OpenAPI/Swagger (`springdoc`)
- Docker + Docker Compose
- JUnit 5 + Mockito + Reactor Test

## Project Structure

```text
src/main/java/com/franchise/api
  |- config
  |- controller
  |- dto
  |- exception
  |- mapper
  |- model
  |- repository
  |- service
```

## How to Run Locally

Prerequisites:

- Java 17+
- Maven 3.9+
- MongoDB running on `localhost:27017` (or custom env vars)

Run:

```bash
mvn clean spring-boot:run
```

Environment variables:

- `MONGO_URI` (default: `mongodb://localhost:27017`)
- `MONGO_DB` (default: `franchise_db`)
- `SERVER_PORT` (default: `8080`)

Swagger UI:

- `http://localhost:8080/swagger-ui.html`

## Run with Docker

```bash
docker compose up --build
```

Services:

- API: `http://localhost:8080`
- MongoDB: `localhost:27017`

## API Endpoints

Core endpoints:

- `POST /api/franchises`
- `POST /api/franchises/{franchiseId}/branches`
- `POST /api/franchises/{franchiseId}/branches/{branchId}/products`
- `DELETE /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}`
- `PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock`
- `GET /api/franchises/{franchiseId}/branches/top-stock-products`

Extra endpoints:

- `PATCH /api/franchises/{franchiseId}/name`
- `PATCH /api/franchises/{franchiseId}/branches/{branchId}/name`
- `PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name`

## Sample Requests

Create franchise:

```bash
curl -X POST http://localhost:8080/api/franchises \
  -H "Content-Type: application/json" \
  -d '{"name":"Franchise One"}'
```

Create branch:

```bash
curl -X POST http://localhost:8080/api/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{"name":"Branch North"}'
```

Create product:

```bash
curl -X POST http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Rice","stock":50}'
```

Update stock:

```bash
curl -X PATCH http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock":80}'
```

Top products by branch:

```bash
curl http://localhost:8080/api/franchises/{franchiseId}/branches/top-stock-products
```

Example response:

```json
[
  {
    "branchName": "Branch North",
    "productName": "Rice",
    "stock": 80
  }
]
```

## Validation and Errors

Rules:

- Names cannot be null or blank
- Stock must be `>= 0`

Domain exceptions:

- Franchise not found
- Branch not found
- Product not found

Standard error response:

```json
{
  "timestamp": "2026-05-01T10:00:00Z",
  "status": 404,
  "message": "Franchise not found: <id>"
}
```

## Testing

Run tests:

```bash
mvn test
```

Includes service-layer unit tests for creation, updates, not-found behavior, and top-stock aggregation.

## Technical Decisions

- Embedded Mongo document aligns with requirement and keeps franchise aggregate consistency.
- Reactive types (`Mono`/`Flux`) are used end-to-end in controller and service.
- Functional transformations (`map`, `flatMap`, `filter`, `switchIfEmpty`) are used for business logic flows.
- UUID generation for branch/product IDs is centralized in model factory methods.
- Docker setup is cloud-ready and environment-driven.
