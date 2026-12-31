# PantryPicks

PantryPicks is a phone-friendly website where food businesses post surplus food and food pantries claim it, so it gets eaten instead of thrown out.

It is also a portfolio project to show Java skill. The backend is the main event: favor clear domain code, good tests and choices that are easy to explain in an interview. After the backend is mostly built well move onto the frontend.

## How to work in this repo

- The owner wants to show off their own Java. For backend features, explain the approach then write.
- Scaffolding, config, Docker, CI and frontend plumbing are fine to write directly.
- Do one milestone at a time (see the end). Don't build ahead.
- Items under "Assumptions" are not confirmed. Ask before building something that is hard to change on top of one.
- Check current docs for Spring Boot 4 instead of relying on memory. Starter names, Jackson and Spring Security changed from version 3.

## Stack

| Part | Choice |
|---|---|
| Backend | Java 25, Spring Boot 4.2, Maven |
| Data | PostgreSQL, Spring Data JPA, Flyway |
| Security | Spring Security, session cookie |
| Backend tests | JUnit, AssertJ, Testcontainers |
| Frontend | React, TypeScript, Vite |
| Running it | Docker Compose, GitHub Actions |



## Layout

```
pantrypicks/
├── backend/
│   ├── src/main/java/com/pantrypicks/
│   │   ├── organization/   businesses, pantries, approval
│   │   ├── user/           accounts, roles
│   │   ├── foodpost/       posting, browsing, expiry
│   │   ├── claim/          claiming, pickup, no-shows, confirming
│   │   ├── notification/   email alerts
│   │   └── config/         security, clock, error handling
│   ├── src/main/resources/db/migration/
│   ├── src/test/java/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/api/            calls to the backend
│   ├── src/components/
│   ├── src/pages/          business, pantry, admin
│   ├── package.json
│   └── Dockerfile
├── docker-compose.yml      backend, frontend, PostgreSQL
├── .github/workflows/
└── README.md
```

## Architecture rules

One Spring Boot app, packaged by feature. Each request goes Controller → Service → Repository → PostgreSQL.

- **Controllers** validate input, call one service method and return a DTO. No business rules.
- **Services** own the transaction and check that this user may do this action.
- **Entities** protect their own rules. Change state with methods such as `post.claim(...)`, never with a public `setStatus`.
- **DTOs** are Java records. Never return a JPA entity from a controller.
- Flyway owns the schema. Set Hibernate to `validate`. Never edit a migration that has been merged.
- Store times as `Instant` in `timestamptz` columns. Inject a `Clock` so tests can control time.
- Return errors as Problem Details (`ProblemDetail`) from one `@RestControllerAdvice`.

## Data model

**Organization:** id, type (`BUSINESS`, `PANTRY`), name, address, area, phone, approval status (`PENDING`, `APPROVED`, `REJECTED`)

**User:** id, email (unique), password hash, role (`MEMBER`, `ADMIN`), organization (empty for admins)

**FoodPost:** id, business, title, category, quantity (text, such as "3 boxes, about 40"), pickup start and end, storage (`ROOM_TEMP`, `REFRIGERATED`, `FROZEN`, `HOT`), allergens, allergens-unknown flag, use-by date (optional), notes, status, version

**Claim:** id, food post, pantry, driver name, expected arrival, pickup code, business-confirmed time, pantry-confirmed time, status, rejection reason, created time, version

A post can have many claims over time, but only one `ACTIVE` claim.

Allergen choices are the nine major US allergens: milk, eggs, fish, shellfish, tree nuts, peanuts, wheat, soy, sesame. A post must list allergens, say there are none, or say they are unknown.

### Post states

| From | Event | To |
|---|---|---|
| AVAILABLE | an approved pantry claims it | CLAIMED |
| AVAILABLE | business removes it | CANCELLED |
| AVAILABLE | pickup window ends | EXPIRED |
| CLAIMED | both sides confirm | COMPLETED |
| CLAIMED | pantry turns the food down | REJECTED |
| CLAIMED | pantry cancels or doesn't show, window still open | AVAILABLE |
| CLAIMED | pantry cancels or doesn't show, window over | EXPIRED |

Claim states: `ACTIVE`, then one of `COMPLETED`, `CANCELLED`, `NO_SHOW` or `REJECTED`.

Any other move throws a domain exception. The expiry job only touches `AVAILABLE` posts, so a late pickup can still be finished.

## Two parts to get right

**Only one pantry can win a claim**
- `FoodPost` has `@Version`. Claiming changes its status, so the slower of two transactions fails.
- Backstop in the database: a partial unique index on `claim (food_post_id) where status = 'ACTIVE'`.
- Return 409 to the loser, with a message that the food was just claimed.
- Test it with Testcontainers: many threads claim one post, exactly one succeeds, and one active claim exists afterward.

**Both sides can confirm at the same time**
- `Claim` has `@Version` too. Without it, two confirmations at once could overwrite each other or never complete the handoff.
- On a conflict, reload and retry. Confirming twice from the same side changes nothing.

**Emails** go out from `@TransactionalEventListener` after the transaction commits, so a failed email can't undo a claim. Use a local mail catcher in development. Never send to real addresses from tests or development.

## API

| Method and path | Who | What |
|---|---|---|
| POST `/api/auth/register` | anyone | create an organization and its first user |
| POST `/api/auth/login`, `/api/auth/logout` | anyone | start or end a session |
| GET `/api/me` | signed in | current user and organization |
| GET `/api/posts` | approved pantry | browse available posts, with paging and filters |
| POST `/api/posts` | approved business | create a post |
| GET `/api/posts/{id}` | owner, approved pantry | post details |
| PUT `/api/posts/{id}` | owner | edit, only while available |
| POST `/api/posts/{id}/cancel` | owner | remove the post |
| GET `/api/posts/mine` | business | own posts |
| POST `/api/posts/{id}/claims` | approved pantry | claim it |
| GET `/api/claims/mine` | pantry | own claims |
| GET `/api/claims/{id}` | both sides | pickup details |
| POST `/api/claims/{id}/confirm` | both sides | confirm the handoff |
| POST `/api/claims/{id}/cancel` | claiming pantry | give it up |
| POST `/api/claims/{id}/no-show` | post owner | nobody came |
| POST `/api/claims/{id}/reject` | claiming pantry | turn the food down, with a reason |
| GET `/api/admin/organizations` | admin | list by approval status |
| POST `/api/admin/organizations/{id}/approve`, `/reject` | admin | decide |

Security:
- Take the organization from the session, never from the request body.
- The exact address, phone and pickup code appear only to the post owner and the pantry holding the claim. Browse results show the area only. Use separate DTOs so they can't leak.
- Use a session cookie with CSRF protection on. In development, proxy `/api` through Vite so both apps share one origin.
- Keep secrets in environment variables. Commit a `.env.example`, never `.env`.

## Frontend

- Design for a phone first, then widen.
- Keep it thin. The backend decides what is allowed.
- Start with plain, unstyled-looking pages. The visual design comes later, and the owner disliked the look of an earlier demo, so ask for sites they like before styling.

## Assumptions (not confirmed)

- Only approved organizations can post or claim.
- The first pantry to claim gets the whole post. Posts can't be split.
- The service is free for both sides.
- Location is an area name. There is no map or distance yet, and the first city is not chosen.
- Food safety rules are not defined. The app records storage and allergens but doesn't judge whether food is safe. Settle this before any real food is handed off.

## Milestones

1. **Scaffold:** folders, Spring Boot app, React app, Docker Compose, CI. Done when `docker compose up` shows a page that reads a health check from the backend.
2. **Data model:** migrations, entities, repositories. Done when the schema loads and repository tests pass.
3. **Core logic:** every state change above, with unit tests and the many-pantries claim test. No controllers yet.
4. **API and security:** endpoints, login, roles, admin approval. Done when tests cover who can and can't call each one.
5. **Plain React pages:** one full handoff from both sides on a phone-sized screen.
6. **Extras:** expiry job, email alerts, API docs.
7. **Design, deploy and README:** the README explains the claim race and the main design choices.
