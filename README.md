# Pulse AI — AI Usage Tracking

Spring Boot API + React dashboard for metering AI token usage, quotas, live analytics, estimated cost from plan overage pricing, and admin billing simulation.

| Layer | Tech |
|-------|------|
| API | Java 21, Spring Boot 3.4, PostgreSQL, Redis, Flyway |
| UI | React, Vite, Tailwind (`frontend/`) |

### What you can do

- **Meter usage** — ingest real provider token counts per request (`POST /api/v1/usage/events`)
- **Quotas & plans** — monthly token limits, subscription plans, simulated billing (Enterprise admin)
- **Playground — Chat** — model picker, simulated completions by default; optional **live** OpenAI/Anthropic when provider keys are set in Settings
- **Playground — Compare models** — same prompt on 2–3 models; side-by-side tokens and estimated cost (sorted cheapest first)
- **Overview & History** — usage logs with estimated cost per request and period cost on the dashboard
- **Live analytics** — WebSocket stream on the dashboard

---

## Quick start (Docker — recommended)

**Requires:** [Docker](https://docs.docker.com/get-docker/) and Docker Compose.

```bash
cd /path/to/APIProject
docker compose up --build
```

| Service | URL |
|---------|-----|
| Dashboard | http://localhost:5173 |
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Postgres | `localhost:5432` (user/pass/db: `aiusage`) |
| Redis | `localhost:6379` |

Stop everything:

```bash
docker compose down
```

Stop and remove database volumes (fresh DB):

```bash
docker compose down -v
```

After changing backend code locally, restart the API so new routes are registered:

```bash
docker compose restart api
# or: stop mvn spring-boot:run and run it again
```

---

## Local development (without Docker for the API)

**Requires:** Java 21, Maven, Node.js 18+, PostgreSQL 16, Redis 7.

### 1. Start Postgres and Redis

**Option A — only infra in Docker:**

```bash
docker compose up postgres redis -d
```

**Option B — Homebrew (macOS):**

```bash
brew services start postgresql@16
brew services start redis
createdb aiusage 2>/dev/null || true
```

Create DB/user if needed (psql):

```sql
CREATE USER aiusage WITH PASSWORD 'aiusage';
CREATE DATABASE aiusage OWNER aiusage;
```

### 2. Run the API

```bash
export INTERNAL_API_SECRET=dev-internal-secret
export JWT_SECRET=development-only-jwt-secret-key-32chars-min
export REDIS_ENABLED=true

mvn spring-boot:run
```

API listens on **http://localhost:8080**. Flyway runs migrations on startup.

### 3. Run the dashboard

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api`, `/admin`, and `/ws` to port 8080 — leave **Base URL** empty in Settings.

---

## First-time setup: API key

The dashboard needs a Pulse API key. Create an application and key with the internal API (use the same `INTERNAL_API_SECRET` as above).

```bash
# 1) Create application
curl -s -X POST http://localhost:8080/internal/v1/applications \
  -H "Content-Type: application/json" \
  -H "X-Internal-Secret: dev-internal-secret" \
  -d '{"name":"My App","description":"Dev","monthlyTokenQuota":1000000}'

# Copy "id" from the response as APPLICATION_ID

# 2) Create API key
curl -s -X POST "http://localhost:8080/internal/v1/applications/APPLICATION_ID/api-keys" \
  -H "Content-Type: application/json" \
  -H "X-Internal-Secret: dev-internal-secret" \
  -d '{"name":"dev-key"}'

# Copy "plainApiKey" (shown once) — starts with auk_
```

In the UI: **Settings** → paste the Pulse API key → save.

Optional: add **OpenAI** and/or **Anthropic** API keys in Settings for live models in the Playground (keys stay in the browser; sent only to your API for provider calls).

Then use **Overview**, **Playground**, and **History**.

---

## Playground

| Tab | Behavior |
|-----|----------|
| **Chat** | `POST /api/v1/ai/chat` — live provider call when the model’s key is set; otherwise realistic **simulated** completion with token metering |
| **Compare models** | `POST /api/v1/ai/compare` — same prompt on 2–3 models; table of tokens + estimated cost; each run is logged to History |

**Estimated cost** uses your plan’s overage rate: `(totalTokens / 1_000_000) × overageCentsPerMillion / 100`. The default **FREE** plan has $0 overage, so estimates show **$0** until you assign a paid plan in Enterprise.

Example compare (replace `YOUR_AUK_KEY`):

```bash
curl -s -X POST http://localhost:8080/api/v1/ai/compare \
  -H "Content-Type: application/json" \
  -H "X-API-Key: YOUR_AUK_KEY" \
  -d '{"prompt":"Summarize token metering in one sentence.","models":["gpt-4o-mini","gpt-4o"]}'
```

If Compare returns “endpoint not found” or a generic 500, the API process is probably an **old build** — restart `mvn spring-boot:run` or `docker compose restart api`.

---

## Log real usage from your AI app (production path)

After each LLM call in **your** application, send the provider’s token counts to Pulse AI:

```http
POST /api/v1/usage/events
X-API-Key: auk_...
Content-Type: application/json

{
  "model": "gpt-4o",
  "operation": "chat.completion",
  "promptTokens": 128,
  "completionTokens": 256,
  "externalRequestId": "chatcmpl-abc123"
}
```

| Source | Map to |
|--------|--------|
| OpenAI `usage.prompt_tokens` | `promptTokens` |
| OpenAI `usage.completion_tokens` | `completionTokens` |
| Anthropic `input_tokens` / `output_tokens` | `promptTokens` / `completionTokens` |

**Full guide:** [docs/INTEGRATE_YOUR_APP.md](docs/INTEGRATE_YOUR_APP.md)

**Examples:**

```bash
export PULSE_API_KEY=auk_...
./examples/curl/log-usage.sh 128 256 gpt-4o
node examples/nodejs/openai-chat.mjs "Hello"
python examples/python/openai_chat.py "Hello"
```

Playground is for demos and testing. Production apps should call **`POST /api/v1/usage/events`** with real provider token counts.

---

## API endpoints (API key)

| Method | Path | Purpose |
|--------|------|---------|
| `GET` | `/api/v1/quota` | Quota, plan code, overage rate, period cost estimate |
| `GET` | `/api/v1/subscription` | Current subscription plan |
| `GET` | `/api/v1/usage/logs` | Paginated usage history |
| `POST` | `/api/v1/usage/events` | Ingest usage (production) |
| `POST` | `/api/v1/ai/simulate` | Simulated completion only |
| `POST` | `/api/v1/ai/chat` | Chat (live or simulated) |
| `POST` | `/api/v1/ai/compare` | Compare 2–3 models on one prompt |

OpenAPI: http://localhost:8080/swagger-ui.html

---

## Default admin login (Enterprise page)

| Field | Value |
|-------|--------|
| Email | `admin@example.com` |
| Password | `change-me-admin` |

Set via `ADMIN_EMAIL` / `ADMIN_PASSWORD` (Docker Compose uses these). Change in production.

---

## Simple commands

### Docker

```bash
docker compose up -d              # start in background
docker compose logs -f api        # follow API logs
docker compose ps                 # service status
docker compose restart api        # restart API after code changes
```

### API (Maven)

```bash
mvn spring-boot:run               # run API
mvn test                          # unit + integration tests (H2 in-memory)
mvn clean package -DskipTests     # build JAR
java -jar target/ai-usage-tracking-api-0.1.0-SNAPSHOT.jar
```

**Tests cover:** `TokenCounter`, `SimulatedCompletionGenerator`, `TokenCostEstimator`, model routing, usage ingest → quota, invalid API key → 401.

### Frontend

```bash
cd frontend
npm install
npm run dev                       # dev server :5173
npm run build                     # production build
npm run preview                   # preview production build
```

### Database (Docker Postgres)

```bash
docker compose exec postgres psql -U aiusage -d aiusage -c '\dt'
```

### Health checks

```bash
curl -s http://localhost:8080/api/v1/quota -H "X-API-Key: YOUR_AUK_KEY"
curl -s -X POST http://localhost:8080/api/v1/ai/chat \
  -H "Content-Type: application/json" \
  -H "X-API-Key: YOUR_AUK_KEY" \
  -d '{"prompt":"Hello","model":"gpt-4o","maxCompletionTokens":128}'
```

### Admin login (JWT)

```bash
curl -s -X POST http://localhost:8080/admin/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"change-me-admin"}'
```

---

## Environment variables (API)

| Variable | Default | Purpose |
|----------|---------|---------|
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/aiusage` | Postgres JDBC URL |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | `aiusage` | DB credentials |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Redis |
| `REDIS_ENABLED` | `true` | Cache + rate limiting |
| `INTERNAL_API_SECRET` | *(empty)* | Required for `/internal/v1/*` |
| `JWT_SECRET` | dev default | Admin JWT (min 32 chars) |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | see above | Bootstrap admin user |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,...` | Browser origins |

---

## Project layout

```
APIProject/
├── src/main/java/                    # Spring Boot API
├── src/main/resources/db/migration/  # Flyway SQL (schema)
├── src/test/                         # Tests (H2 + migration-h2/)
├── frontend/                         # Pulse AI dashboard
├── docs/                             # Integration guides
├── examples/                         # curl, Node, Python samples
├── docker-compose.yml                # Postgres + Redis + API + dashboard
├── Dockerfile                        # API image
└── pom.xml
```

**Note:** There is no `.db` file in the repo. Data lives in PostgreSQL (Docker volume `postgres_data` or your local Postgres data directory).

---

## UI routes

| Path | Page |
|------|------|
| `/` | Landing |
| `/dashboard` | Overview (quota, live feed, period cost estimate) |
| `/playground` | Chat and Compare models tabs |
| `/history` | Usage logs with estimated cost per row |
| `/settings` | Pulse API key, optional provider keys, base URL |
| `/admin` | Enterprise admin (plans, billing simulation) |
