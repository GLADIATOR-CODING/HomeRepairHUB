# Home Repair Service Hub — Lab 02

Spring Boot REST API for managing **Customer Profiles** and **Repair Requests** with Spring Data JPA persistence.

- **Base package:** `edu.sst.homerepairservicehub`
- **Entry point:** `HomeRepairServiceHubApplication`
- **Modules:** `CustomerProfile` (`/api/profiles`) and `RepairRequest` (`/api/listings`)

---

## 1. Setup & Database Instructions

### Prerequisites
- **Java 17** (or newer JDK)
- Maven Wrapper (`mvnw` / `mvnw.cmd` included in the repository)

### Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```
The server starts on `http://localhost:8080`.

### Database Configuration
The application uses a persistent **file-based H2 relational database** configured in `src/main/resources/application.properties`:
- **JDBC URL:** `jdbc:h2:file:./data/homerepairdb;AUTO_SERVER=TRUE`
- **Driver:** `org.h2.Driver`
- **Username:** `sa` *(empty password)*
- **Schema management:** `spring.jpa.hibernate.ddl-auto=update`
- **H2 Console:** `http://localhost:8080/h2-console`

Because data is stored in `./data/homerepairdb` (ignored by Git via `.gitignore`), created profiles and repair request listings **survive application restarts**.

---

## 2. API Endpoints & Examples

### Customer Profiles (`/api/profiles`)

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/profiles` | Create a customer profile | `201 Created` |
| `GET` | `/api/profiles` | List all customer profiles | `200 OK` |
| `GET` | `/api/profiles/{id}` | Get a customer profile by ID | `200 OK` |
| `PUT` | `/api/profiles/{id}` | Replace full editable state | `200 OK` |
| `PATCH` | `/api/profiles/{id}` | Partially update supplied fields | `200 OK` |
| `GET` | `/api/profiles/search?tag=...` | Search profiles by exact tag (case-insensitive, distinct) | `200 OK` |

#### Example: Create Profile (`POST /api/profiles`)
```json
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "tags": ["north-district"]
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "tags": ["north-district"]
}
```

### Repair Requests (`/api/listings`)

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/listings` | Create a repair request linked to an existing owner | `201 Created` |
| `GET` | `/api/listings` | List all repair requests | `200 OK` |
| `GET` | `/api/listings/{id}` | Get a repair request by ID | `200 OK` |
| `PUT` | `/api/listings/{id}` | Replace full editable state | `200 OK` |
| `PATCH` | `/api/listings/{id}` | Partially update supplied fields | `200 OK` |
| `GET` | `/api/listings/search?tag=...` | Search listings by exact tag (case-insensitive, distinct) | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}` | List all requests belonging to an existing owner | `200 OK` |

#### Example: Create Repair Request (`POST /api/listings`)
```json
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "ownerId": 1
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "ownerId": 1
}
```

### Error Status Codes
- **`400 Bad Request`**: Null request body, blank required strings (`name`, `email`, `description`, `title`, search `tag`), malformed `email`, `null` tags list or blank tag entries, or `null` `ownerId` on create/`PUT`.
- **`404 Not Found`**: Missing `CustomerProfile` ID, missing `RepairRequest` ID, or unknown `ownerId` on create, `PUT`, `PATCH`, or `/api/listings/by-owner/{ownerId}`.
- **`409 Conflict`**: Duplicate `email` (case-insensitive) when creating or updating a `CustomerProfile`.

---

## 3. DTO & Update Decisions

- **DTO Separation:** Controllers only accept request DTOs (`*CreateRequest`, `*ReplaceRequest`, `*PatchRequest`) and return response DTOs (`*Response`) defined as Java `record`s in `edu.sst.homerepairservicehub.dto`. JPA entities (`CustomerProfile`, `RepairRequest`) remain strictly inside the repository and service layers, and generated IDs are never overwritten on updates.
- **Tag Normalization:** On writes, tags are trimmed, checked to ensure no blank entries exist (`400`), and deduplicated case-insensitively while preserving insertion order. Tag searches use custom JPQL with bound parameters (`LOWER(t) = LOWER(:tag)`) and `DISTINCT` so mixed-case queries match complete tags without duplicates.
- **`PUT` vs. `PATCH` and Explicit `null` Handling:**
  - **`PUT` (`/api/profiles/{id}`, `/api/listings/{id}`):** Replaces the full editable state. Every field (`name`/`email`/`description`/`tags` or `title`/`description`/`tags`/`ownerId`) is required and validated; missing or `null` fields return `400 Bad Request`.
  - **`PATCH` (`/api/profiles/{id}`, `/api/listings/{id}`):** Uses `CustomerProfilePatchRequest` and `RepairRequestPatchRequest` Java records. Both **omitted JSON properties** and **explicit JSON `null` values** deserialize to `null` in the record and **preserve the existing persisted value** in the database. Passing a non-null blank string (e.g. `""` or `"   "`) returns `400 Bad Request`, while passing `"tags": []` explicitly clears the tag list.

---

## 4. Verification & Postman Collection

A complete Postman collection is included at:
- `postman/home-repair-service-hub.postman_collection.json`

### How to Verify
1. Start the app with `.\mvnw.cmd spring-boot:run`.
2. Import `postman/home-repair-service-hub.postman_collection.json` into Postman.
3. Run folders **1. Customer Profiles**, **2. Repair Requests**, and **3. Error Cases (400 / 404 / 409)** in order (each request includes test assertions for status codes and response payloads):
   - Creates `Sam Patel` (`sam@example.test`, `north-district`) and `Leaking kitchen tap` (`plumbing`) under that profile.
   - Verifies mixed-case tag searches (`NORTH-DISTRICT`, `Plumbing`), empty-array results (`[]`) on unknown tags, owner lookup, `PUT` full replacement, and `PATCH` partial updates with explicit `null` preserving untouched fields.
   - Verifies `409` duplicate email, `400` invalid input / blank search tag, and `404` missing profile, listing, or unknown owner.
4. **Persistence check:** Stop the Spring Boot process (`Ctrl+C`), start it again with `.\mvnw.cmd spring-boot:run`, and run `GET /api/profiles` and `GET /api/listings` to confirm all records remain persisted in `./data/homerepairdb`.

### Verification Results

Verified end-to-end against the running Spring Boot application using the Postman collection (`postman/home-repair-service-hub.postman_collection.json`):

| Check | Outcome |
| :--- | :--- |
| **CustomerProfile CRUD (`/api/profiles`)** | `POST` (`201`), `GET` all & by ID (`200`), `PUT` replace (`200`), `PATCH` partial update (`200`) all return DTO responses |
| **RepairRequest CRUD (`/api/listings`)** | `POST` (`201`), `GET` all & by ID (`200`), `PUT` replace (`200`), `PATCH` partial update (`200`) all return DTO responses with `ownerId` |
| **Tag Search (`searchByTag`)** | Mixed-case queries (`NORTH-DISTRICT`, `Plumbing`) match exact tags case-insensitively with distinct results; unmatched tags return `200` `[]` |
| **Owner Lookup (`/api/listings/by-owner/{ownerId}`)** | Existing owner returns associated listings (`200`); unknown owner returns `404 Not Found` |
| **`PUT` vs. `PATCH` & Explicit `null`** | `PUT` replaces full editable state; `PATCH` with explicit `null` updates only supplied fields while preserving existing fields |
| **Error Responses (`400` / `404` / `409`)** | Invalid inputs & blank search tags return `400`; missing profiles, listings, or owners return `404`; duplicate email (case-insensitive) returns `409` |
| **Persistence Across Restart** | Saved records remain intact and retrievable via `GET /api/profiles` and `GET /api/listings` after stopping and restarting the server |
