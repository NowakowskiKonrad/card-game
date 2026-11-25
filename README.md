# Card Game API

REST API for a 1v1 turn-based card game built with Java 21 and Spring Boot.

## Tech Stack

- Java 21, Spring Boot 4.1.1
- Spring Security, JWT
- Spring Data JPA, PostgreSQL 17, Flyway
- Vavr, Jackson
- JUnit 5, MockMvc, Testcontainers
- Maven, Docker Compose

## Architecture

- Pure Java domain engine separated from Spring and persistence layers, using immutable records and seeded RNG.
- Domain rule violations are modeled as a sealed `GameError` hierarchy returned via Vavr `Either` and mapped to RFC 7807 `ProblemDetail` responses.
- Game actions are implemented using the Command pattern with polymorphic Jackson serialization and stored in PostgreSQL `JSONB` columns for match state snapshots and sequential event logs.
- Match state responses are projected per player to hide the opponent's hand contents.
- Internal database primary keys are isolated from public UUID identifiers exposed via the API.

## Getting Started

### Prerequisites

- JDK 21+
- Docker

### Run Locally

```bash
docker compose up -d
```

The API starts on `http://localhost:8080` and Flyway automatically runs schema migrations and seeds five starter cards.

### Run Tests

```bash
./mvnw test
```

Integration and end-to-end tests spin up an isolated PostgreSQL instance via Testcontainers.

### Configuration

| Variable | Default |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/cardgame` |
| `DB_USERNAME` | `cardgame` |
| `DB_PASSWORD` | `cardgame` |
| `JWT_SECRET` | Built-in Base64 fallback key |

## API Endpoints

All routes except `/api/auth/**` require a `Bearer` token in the `Authorization` header.

### Auth
- `POST /api/auth/register` - create account and player profile
- `POST /api/auth/login` - authenticate and get JWT

### Players & Cards
- `GET /api/players` - list other registered players
- `GET /api/players/{publicId}` - get player details
- `GET /api/cards` - list base card catalog
- `GET /api/cards/{id}` - get base card details

### Deck
- `GET /api/deck/me` - get current player's deck
- `GET /api/deck/{playerId}` - get a player's deck
- `POST /api/deck/me/cards` - add card instances to deck, up to 30 total
- `DELETE /api/deck/me/cards/{instanceId}` - remove a card instance from deck
- `GET /api/card-instances/{id}` - get card instance details

### Match
- `GET /api/game` - list active matches
- `POST /api/game` - start a match between two players with at least 5 cards each
- `GET /api/game/{matchId}` - get match state from the authenticated player's perspective
- `POST /api/game/{matchId}/move` - submit a `PLAY_CARD`, `END_TURN`, or `FORFEIT_GAME` command
