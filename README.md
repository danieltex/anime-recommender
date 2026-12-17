# Anime Recommender

A full-stack web application for tracking anime watch history, rating titles, and sharing collaborative public recommendation lists where others can vote on or add animes.

## Tech Stack

- **Backend:** Micronaut (Kotlin), PostgreSQL, Flyway, Micronaut Data JDBC, OpenAPI
- **Frontend:** Vue 3, Vite, TypeScript, Vue Router
- **Auth:** Google OAuth 2.0 (JWT session tokens)
- **Catalog:** Periodic sync from `anime-offline-database`

## Project Structure

```text
anime-recommender/
├── backend/             # Micronaut (Kotlin) API & Flyway migrations
├── frontend/            # Vue.js web application
├── docker-compose.yml   # Local PostgreSQL database
└── .env.example         # Environment variable template
```

## Running (works offline)

Requirements: Java 21, Node 20+, PostgreSQL. Docker is optional.

**1. Database** — either:

```bash
docker compose up -d          # with Docker
# or, with a local PostgreSQL server already running:
scripts/setup-db.sh           # creates role app_user / database anime_recommender
```

**2. Backend** (port 8080) — Flyway migrates the schema and the bundled 56-anime sample is imported:

```bash
cd backend && ./gradlew run
```

**3. Frontend** (port 5173, proxies `/api` to the backend):

```bash
cd frontend && npm install && npm run dev
```

**Before going offline**, run `cd backend && ./gradlew build -x test` and `npm install` once with internet
access so Gradle (wrapper distribution, plugins, dependencies) and npm caches are warm. If the Gradle wrapper
can't download its distribution, use an installed Gradle instead (`gradle run`). `./gradlew test` needs Docker
(Micronaut test-resources starts a PostgreSQL container).

The sample lives in `backend/src/main/resources/fixtures/anime-sample.jsonl` (a hand-picked subset of
`anime-offline-database`). To import the full dump instead, put it in `data/` (git-ignored) and set
`CATALOG_IMPORT_PATH=data/anime-offline-database.jsonl`. Cover images are remote URLs, so offline the UI
shows placeholders.

## Attribution

The sample fixture (`backend/src/main/resources/fixtures/anime-sample.jsonl`) was created from
[cedya77/anime-offline-database](https://github.com/cedya77/anime-offline-database), which is licensed under
the Open Data Commons Open Database License (ODbL) v1.0 and Database Contents License (DbCL) v1.0.
