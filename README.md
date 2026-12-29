# Home Repair Service Hub — Lab 03

Spring Boot REST API for managing **Customer Profiles** and **Repair Requests** with Spring Data JPA persistence, Jakarta Bean Validation, database-level pagination, custom exceptions, and centralized error handling.

- **Base package:** `edu.sst.homerepairservicehub`
- **Entry point:** `HomeRepairServiceHubApplication`
- **Modules:** `CustomerProfile` (`/api/profiles`) and `RepairRequest` (`/api/listings`)

---

## 1. Setup & Database Instructions

### Prerequisites
- **Java 17** (or newer JDK)
- Maven Wrapper (`mvnw` / `mvnw.cmd` inside `home-repair-hub/`)

### Run the Application
```powershell
cd home-repair-hub
.\mvnw.cmd spring-boot:run
```
The server starts on `http://localhost:8080`.

### Run Automated Tests
```powershell
cd home-repair-hub
.\mvnw.cmd test
```
Tests run against an isolated in-memory H2 database (`jdbc:h2:mem:lab03testdb;DB_CLOSE_DELAY=-1`) so they do not modify local persisted data.

### Database Configuration
Configured in `home-repair-hub/src/main/resources/application.properties`:
- **JDBC URL:** `jdbc:h2:file:./data/homerepairdb;AUTO_SERVER=TRUE`
- **Driver:** `org.h2.Driver`
- **Username:** `sa` *(empty password)*
- **Schema management:** `spring.jpa.hibernate.ddl-auto=update`
- **H2 Console:** `http://localhost:8080/h2-console`

---

## 2. API Endpoints

### Customer Profiles (`/api/profiles`)

| Method | Endpoint | Query / Path Rules | Return DTO | Status |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/profiles` | `@Valid CustomerProfileCreateRequest` | `CustomerProfileResponse` | `201 Created` |
| `GET` | `/api/profiles` | `page` (default `0`, min `0`), `size` (default `10`, `1–100`) | `CustomerProfilePageResponse` | `200 OK` |
| `GET` | `/api/profiles/{id}` | `id` positive integer | `CustomerProfileResponse` | `200 OK` |
| `PUT` | `/api/profiles/{id}` | `id` positive, `@Valid CustomerProfileReplaceRequest` | `CustomerProfileResponse` | `200 OK` |
| `PATCH` | `/api/profiles/{id}` | `id` positive, `@Valid CustomerProfilePatchRequest` | `CustomerProfileResponse` | `200 OK` |
| `GET` | `/api/profiles/search` | `tag` required (trimmed, `1–40` chars), `page`, `size` | `CustomerProfilePageResponse` | `200 OK` |

### Repair Requests (`/api/listings`)

| Method | Endpoint | Query / Path Rules | Return DTO | Status |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/listings` | `@Valid RepairRequestCreateRequest` | `RepairRequestResponse` | `201 Created` |
| `GET` | `/api/listings` | `page` (default `0`, min `0`), `size` (default `10`, `1–100`) | `RepairRequestPageResponse` | `200 OK` |
| `GET` | `/api/listings/{id}` | `id` positive integer | `RepairRequestResponse` | `200 OK` |
| `PUT` | `/api/listings/{id}` | `id` positive, `@Valid RepairRequestReplaceRequest` | `RepairRequestResponse` | `200 OK` |
| `PATCH` | `/api/listings/{id}` | `id` positive, `@Valid RepairRequestPatchRequest` | `RepairRequestResponse` | `200 OK` |
| `GET` | `/api/listings/search` | `tag` required (trimmed, `1–40` chars), `page`, `size` | `RepairRequestPageResponse` | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `ownerId` positive (must exist else `404`), `page`, `size` | `RepairRequestPageResponse` | `200 OK` |

---

## 3. Validation Rules & PATCH Semantics

| Field | Rule |
| :--- | :--- |
| `name` / `title` | Required for `POST`/`PUT`, nonblank, `2–100` characters after trimming |
| `email` | Required for `POST`/`PUT`, valid email format, at most `254` characters, unique (case-insensitive) |
| `description` | Required for `POST`/`PUT`, nonblank, `5–1000` characters after trimming |
| `tags` | Required array for `POST`/`PUT`, `0–10` entries, each nonblank and `1–40` characters after trimming (deduplicated case-insensitively on save) |
| `ownerId` | Required for listing `POST`/`PUT`, positive integer, must reference an existing `CustomerProfile` |
| `page` / `size` | `page >= 0` (default `0`), `1 <= size <= 100` (default `10`) |

### `PATCH` Behaviour (Updated in Lab 03)
- `CustomerProfilePatchRequest` and `RepairRequestPatchRequest` track which JSON properties were explicitly supplied (`*Provided` flags).
- **Omitted fields** remain unchanged.
- **Explicit `null`** for any required field (e.g. `{"name": null}` or `{"tags": null}`) returns **`400 Bad Request`** and leaves stored data unchanged.
- **`{"tags": []}`** is allowed and clears the tag list.
- **Empty `{}`** is a valid no-op and returns `200 OK` with the unchanged resource.

---

## 4. Pagination Response DTOs

`CustomerProfilePageResponse` and `RepairRequestPageResponse` wrap paged database queries sorted consistently by generated `id` ascending:

```json
{
  "content": [ ... ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```
- When there are **no matches**, `content` is `[]`, `totalElements` is `0`, `totalPages` is `0`, and both `first` and `last` are `true`.
- When requesting an **out-of-range page**, the API returns `200 OK` with `content: []` and accurate `totalElements` / `totalPages`.

---

## 5. Custom Exceptions & Centralized Error Response

All exceptions are handled by `edu.sst.homerepairservicehub.exception.GlobalExceptionHandler` (`@RestControllerAdvice`), returning `edu.sst.homerepairservicehub.dto.ErrorResponse`:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "name": "must be between 2 and 100 characters"
  }
}
```

| Exception / Condition | Handler Method | HTTP |
| :--- | :--- | :--- |
| `CustomerProfileNotFoundException` | `handleCustomerProfileNotFound` | `404` |
| `RepairRequestNotFoundException` | `handleRepairRequestNotFound` | `404` |
| `DuplicateCustomerProfileEmailException` | `handleDuplicateCustomerProfileEmail` | `409` |
| `InvalidRequestException` | `handleInvalidRequest` | `400` |
| `MethodArgumentNotValidException` | `handleBodyValidation` | `400` |
| `ConstraintViolationException`, `HandlerMethodValidationException` | `handleParameterValidation` | `400` |
| `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` | `handleMalformedRequest` | `400` |
| `HttpRequestMethodNotSupportedException` | `handleMethodNotSupported` | `405` |
| `HttpMediaTypeNotSupportedException` | `handleMediaTypeNotSupported` | `415` |
| `NoResourceFoundException` | `handleNoResourceFound` | `404` |
| `Exception` (logged server-side, returns `"Internal server error"`) | `catchAll` | `500` |

---

## 6. Verification & Postman Collection

- **Postman collection:** `home-repair-hub/postman/home-repair-service-hub.postman_collection.json`
  - Covers valid CRUD, trimming/deduplication, all 5 paginated routes, out-of-range page, empty search, `plumbing` tag search, `PATCH` `{}` no-op, `PATCH` `{"tags": []}`, explicit `null` rejection, invalid IDs/paging, malformed JSON, `404`, `405`, `409`, and `415`.

### Automated Test Results (`.\mvnw.cmd test`)
- **`HomeRepairServiceHubApplicationTests`**: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
  - Verified full Lab 02/03 workflow, trimming & tag deduplication, empty `PATCH` no-op, `[]` clearing tags, all 5 paginated routes, out-of-range page, and empty search (`totalPages=0`, `first=true`, `last=true`).
  - Verified invalid `POST`/`PATCH` (including explicit `null` leaving stored data unchanged), invalid IDs (`0`, `-1`, `abc`), invalid paging (`page=-1`, `size=101`), blank tag search, `409` duplicate email, `404` missing resources & unknown owner, malformed JSON, `405`, and `415`.
  - Verified `catchAll` with a simulated unexpected `RuntimeException`, returning `500` with message `"Internal server error"` and `errors: {}`.
