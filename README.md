# Instruments Service

Minimal Kotlin + Ktor service for the Instruments API.

## Run

```powershell
.\gradlew.bat run
```

Service starts on `http://localhost:8080`.

## Databases (Docker)

Create or update `.env` and start services:

```powershell
docker compose up -d
```

Stop services:

```powershell
docker compose down
```

## Optional PostgreSQL

Set these environment variables to enable PostgreSQL:

- `JDBC_DATABASE_URL`
- `DB_USER`
- `DB_PASSWORD`

Enable auto-migrations (create missing tables) with:

- `database.autoMigrate=true` in `src/main/resources/application.conf`

## Endpoints

- `GET /instruments?query=&type=&sort=&order=&limit=&offset=`
- `GET /instruments/{id}`

## Examples

```powershell
curl "http://localhost:8080/instruments?query=ga&type=stock&sort=change&order=desc&limit=5&offset=0"
curl "http://localhost:8080/instruments/SBER"
```

Swagger UI: `http://localhost:8080/swagger`
