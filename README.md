# APIBridge

APIBridge is a portfolio demonstration for API teams comparing OpenAPI 3.x releases. It identifies selected breaking changes, explains impact with **deterministic rules** (no external AI model), stores analyses, generates a JSON mapping and Java transformation helper for supported request changes, and demonstrates a real legacy-user request flowing through a Spring service into persistence.

![APIBridge Overview dashboard](docs/screenshots/overview.png)

![APIBridge Bridge Simulator](docs/screenshots/bridge-simulator.png)

## Start here: project entry points

- **Backend main file:** [`ApiBridgeApplication.java`](backend/src/main/java/com/apibridge/api/ApiBridgeApplication.java) starts the Spring Boot application.
- **Frontend main file:** [`main.tsx`](frontend/src/main.tsx) mounts the React application and dashboard navigation.

### Folder map

```text
backend/src/main/java/com/apibridge/api/  Spring Boot application
  comparator/                             OpenAPI change detection + explanations
  controller/                             REST endpoints
  generator/                              JSON/Java adapter artifacts
  persistence/                            Database entities and repositories
  service/                                Analysis, bridge, and event logic
backend/src/main/resources/
  db/migration/                           Existing Flyway schema history
  samples/                                Bundled demo contracts
backend/src/test/java/com/apibridge/api/  Backend and integration tests
frontend/src/                             React/TypeScript dashboard
  main.tsx                                Frontend entry point
  styles.css                              Responsive application styles
  analysis-utils.ts                       Finding filters
samples/                                  User-facing OpenAPI examples
docs/screenshots/                         UI screenshots
```

## What works today

- Compare uploaded OpenAPI JSON/YAML files, or run the bundled v1/v2 example.
- Persist contracts and findings using Spring Data JPA and Flyway; see saved project analysis history.
- Detect removed paths and operations, path moves (when a stable `operationId` or unique matching operation shape identifies the move), request/response field removals, newly required fields, field type changes, removed enum values, and same-type field renames.
- Review severity, endpoint and method, old/new field values, a rule-based explanation, recommended action, and whether a request-side mapping is safe.
- Generate downloadable `adapter-mapping.json` and `LegacyApiAdapter.java`. The JSON artifact separates supported mappings from `manualReviewRequired` findings.
- Send a v1 user request to the actual Spring bridge, apply the persisted mapping rules, call the v2 user service, and store successful/rejected transformation events with timestamps.
- Run backend tests against H2 using the existing Flyway migrations; run frontend type-check/build and focused filtering tests.

## Architecture

```mermaid
flowchart LR
  Browser["React + TypeScript dashboard"] -->|"REST / JSON, multipart"| API["Spring Boot API"]
  API --> Parser["OpenAPI parser"]
  Parser --> Compare["Contract comparator"]
  Compare --> Explain["Rule-based explanation provider"]
  Compare --> Store["JPA repositories"]
  API --> Rules["Persisted adapter rules"]
  Rules --> Bridge["Legacy v1 bridge"]
  Bridge --> Current["v2 users service"]
  Current --> DB[("PostgreSQL local / H2 tests")]
  Bridge --> Events["Transformation event history"]
  Events --> DB
  Store --> DB
  API --> Artifacts["JSON mapping + Java source"]
```

The comparison explanations are not AI-generated. `ChangeExplanationProvider` is the seam for a future provider; the configured implementation is `RuleBasedChangeExplanationProvider`. No model credentials are required.

## Run locally

Prerequisites: Java 25, Maven 3.9+, Node.js 20+, and npm. Docker Desktop is only required when choosing PostgreSQL.

### Option A: H2 local demo (no Docker)

Start the backend from `backend/`:

```powershell
cd backend
& "$HOME\tools\apache-maven-3.9.10\bin\mvn.cmd" spring-boot:run
```

The default profile uses an in-memory H2 database at port 8080. Seeded adapter rules initialize on startup; user, event, and analysis data is ephemeral and disappears when the process stops.

Start the frontend from `frontend/` in a second terminal:

```powershell
cd frontend
npm ci
npm run dev -- --host 127.0.0.1
```

Open <http://localhost:5173>. The API is at <http://localhost:8080>; Swagger UI is at <http://localhost:8080/swagger-ui.html>.

The Vite development server proxies `/api` requests to `http://localhost:8080`, avoiding browser CORS errors during local development. If **Analysis History** shows “Failed to fetch,” make sure the backend is running; after changing `vite.config.ts`, restart the frontend dev server so it loads the proxy configuration.

### Option B: local PostgreSQL

From the project root:

```powershell
docker compose up -d postgres
```

Then start the backend with the local profile:

```powershell
cd backend
& "$HOME\tools\apache-maven-3.9.10\bin\mvn.cmd" spring-boot:run "-Dspring-boot.run.profiles=local"
```

The local profile defaults to `localhost:5432`, database/user/password `apibridge`. Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` to override. The existing Flyway V1 and V2 migrations create the project, contract, analysis, finding, artifact, user, adapter-rule, and transformation-event tables. This implementation does not modify or replace those migrations.

## Deploy the backend to Render

Create a Render Blueprint from this repository and Render will use [`render.yaml`](render.yaml) to build the Spring Boot API from [`backend/Dockerfile`](backend/Dockerfile). The app listens on Render's `PORT` environment variable (and defaults to port 8080 locally). The root endpoint is used as the health check.

The default deployment uses the in-memory H2 database, so stored analyses and other data are temporary and can be lost when the service restarts. For persistent data, create a Render PostgreSQL database and configure the service with `SPRING_PROFILES_ACTIVE=local`, `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` using the database's internal connection values.

## Try it

1. Choose **New Analysis** and run the bundled example (or upload old and new specs).
2. Review findings and filters on **Overview**.
3. Generate/download artifacts under **Adapter Artifacts**.
4. Submit a request under **Bridge Simulator**. A successful response is written to the current users table and the transformation event history. Use `status: "trial"` to demonstrate a structured rejection.

Bundled contracts are also available at [`samples/old-api.yaml`](samples/old-api.yaml) and [`samples/new-api.yaml`](samples/new-api.yaml). The demo API loads its copies from `backend/src/main/resources/samples/`.

### API examples

Run the saved bundled comparison:

```powershell
Invoke-WebRequest -UseBasicParsing -Method Post http://localhost:8080/api/analyses/demo
```

Compare uploaded files:

```powershell
curl.exe -F "oldSpec=@samples/old-api.yaml" -F "newSpec=@samples/new-api.yaml" http://localhost:8080/api/analyses/compare
```

Send a legacy request through the bridge:

```powershell
curl.exe -X POST http://localhost:8080/api/bridge/v1/users -H "Content-Type: application/json" -d "{\"fullName\":\"Grace Hopper\",\"age\":85,\"status\":\"active\"}"
```

Expected behavior: `fullName` becomes `displayName`, integer `age` becomes a string, and the configured demo rule adds `migration@example.com`. The bridge calls the v2 user service and returns its created-user response. A legacy `trial` status is rejected with HTTP 422 and a persisted `REJECTED` event.

Other useful endpoints:

| Endpoint | Purpose |
|---|---|
| `POST /api/analyses/compare` | Compare multipart uploads or JSON-provided specs |
| `POST /api/analyses/demo` | Save an analysis from the bundled contracts |
| `GET /api/analyses/{id}` | Retrieve a saved analysis |
| `POST /api/analyses/{id}/adapter` | Generate and persist JSON/Java adapter artifacts |
| `POST /api/analyses/{id}/simulate` | Transform a JSON object using the user demo's built-in rules |
| `GET /api/projects` and `/api/projects/{id}/analyses` | Browse saved projects and comparisons |
| `POST /api/bridge/v1/users` | Exercise the live legacy-to-current bridge |
| `GET /api/transformation-events` | Inspect recent persisted outcomes |
| `/api/v2/users` | Current users API |

## Supported change checks and safety boundaries

| Change type | Detection | Generated mapping |
|---|---|---|
| Removed endpoint / HTTP operation | Yes | Manual review |
| Path move | Yes when `operationId` or a unique operation-shape match exists | Manual review |
| Request field removal | Yes | Manual review |
| Response field removal | Yes | Manual review |
| Required field addition | Yes | Manual review; no default is guessed |
| Type change | Yes | Request integer-to-string only |
| Enum value removal | Yes | Manual review; no semantic replacement is guessed |
| Same-type field rename | Yes | Request rename only |

Generated Java uses Jackson Databind and implements supported request-side renames and integer-to-string conversion. It is an adapter helper, not a complete API gateway: it does not route endpoints, validate the full target OpenAPI schema, synthesize required-field values, remap enums, or adapt responses. Findings outside the supported mapping set are listed in the JSON file as `manualReviewRequired`.

Generated artifacts are limited to JSON mappings and Java source; no executable binary adapter is generated. Historical database fields are retained to preserve the existing schema and migrations.

## Tests and builds

From the backend directory:

```powershell
& "$HOME\tools\apache-maven-3.9.10\bin\mvn.cmd" test
```

From the frontend directory:

```powershell
npm ci
npm test
npm run build
```

Tests exercise the bundled analysis, persistence, generated artifact shape, bridge success/rejection and event history, comparator change cases, and frontend finding filters. See the latest verified command results in [`PROJECT_REPORT.md`](PROJECT_REPORT.md).

## Screenshots

The screenshots above are checked-in captures of the local Overview and Bridge Simulator. They demonstrate the UI only; analysis, persistence, and bridge claims are backed by the automated tests and API behavior above.
