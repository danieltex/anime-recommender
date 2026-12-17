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