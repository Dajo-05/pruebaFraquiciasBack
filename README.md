# Franchise API - Prueba tecnica de backend reactivo

Backend reactivo construido con Java 17, Spring Boot 3, WebFlux y MongoDB Reactivo para gestionar franquicias, sucursales y productos.

## Arquitectura

Arquitectura limpia por capas:

- `controller`: endpoints REST reactivos
- `service`: reglas de negocio y operaciones de dominio
- `repository`: persistencia reactiva con MongoDB
- `model`: documentos embebidos de Mongo
- `dto`: records inmutables para request/response
- `mapper`: transformacion de documento a dto
- `exception`: errores de dominio y manejador global
- `config`: configuracion de OpenAPI

MongoDB usa un **modelo embebido**: un documento de franquicia incluye sucursales y productos.

## Stack tecnologico

- Java 17
- Spring Boot 3
- Spring WebFlux
- Spring Data Reactive MongoDB
- Bean Validation
- OpenAPI/Swagger (`springdoc`)
- Docker + Docker Compose
- JUnit 5 + Mockito + Reactor Test

## Estructura del proyecto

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

## Como ejecutar en local

Prerequisitos:

- Java 17+
- Maven 3.9+
- MongoDB ejecutandose en `localhost:27017` (o variables de entorno personalizadas)

Ejecucion:

```bash
mvn clean spring-boot:run
```

Variables de entorno:

- `MONGO_URI` (por defecto: `mongodb://localhost:27017`)
- `MONGO_DB` (por defecto: `franchise_db`)
- `SERVER_PORT` (por defecto: `8080`)

Swagger UI:

- `http://localhost:8080/swagger-ui.html`

## Ejecucion con Docker

```bash
docker compose up --build
```

Servicios:

- API: `http://localhost:8080`
- MongoDB: `localhost:27017`

## Endpoints de la API

Endpoints principales:

- `POST /api/franchises`
- `POST /api/franchises/{franchiseId}/branches`
- `POST /api/franchises/{franchiseId}/branches/{branchId}/products`
- `DELETE /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}`
- `PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock`
- `GET /api/franchises/{franchiseId}/branches/top-stock-products`

Endpoints extra:

- `PATCH /api/franchises/{franchiseId}/name`
- `PATCH /api/franchises/{franchiseId}/branches/{branchId}/name`
- `PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name`

## Solicitudes de ejemplo

Crear franquicia:

```bash
curl -X POST http://localhost:8080/api/franchises \
  -H "Content-Type: application/json" \
  -d '{"name":"Franchise One"}'
```

Crear sucursal:

```bash
curl -X POST http://localhost:8080/api/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{"name":"Branch North"}'
```

Crear producto:

```bash
curl -X POST http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Rice","stock":50}'
```

Actualizar stock:

```bash
curl -X PATCH http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock":80}'
```

Productos con mayor stock por sucursal:

```bash
curl http://localhost:8080/api/franchises/{franchiseId}/branches/top-stock-products
```

Respuesta de ejemplo:

```json
[
  {
    "branchName": "Branch North",
    "productName": "Rice",
    "stock": 80
  }
]
```

## Validaciones y errores

Reglas:

- Los nombres no pueden ser nulos ni vacios
- El stock debe ser `>= 0`

Excepciones de dominio:

- Franquicia no encontrada
- Sucursal no encontrada
- Producto no encontrado

Respuesta estandar de error:

```json
{
  "timestamp": "2026-05-01T10:00:00Z",
  "status": 404,
  "message": "Franchise not found: <id>"
}
```

## Pruebas

Ejecutar pruebas:

```bash
mvn test
```

Incluye pruebas unitarias de la capa de servicio para creacion, actualizaciones, escenarios de no encontrado y agregacion de mayor stock.

## Decisiones tecnicas

- El documento embebido en Mongo se alinea con el requerimiento y mantiene la consistencia del agregado de franquicia.
- Los tipos reactivos (`Mono`/`Flux`) se usan de extremo a extremo en controller y service.
- Se usan transformaciones funcionales (`map`, `flatMap`, `filter`, `switchIfEmpty`) en los flujos de logica de negocio.
- La generacion de UUID para IDs de sucursal/producto esta centralizada en metodos factory del modelo.
- La configuracion con Docker esta lista para nube y guiada por variables de entorno.
