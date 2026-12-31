# PantryPicks

Food businesses post surplus food, and food pantries claim it, so it gets eaten instead of thrown out.

> Work in progress. A full write-up of the design comes later.

## Run it

You need Docker.

```sh
cp .env.example .env   # then change the password
docker compose up --build
```

Open http://localhost:5173. The page shows the backend's health check.

## Develop

- Backend (Java 25): `cd backend && ./mvnw spring-boot:run`
- Frontend (Node 20.19+): `cd frontend && npm install && npm run dev`

The Vite dev server proxies `/api` to the backend on port 8080.
