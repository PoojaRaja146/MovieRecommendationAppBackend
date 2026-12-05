# Movie Recommendation Service: Spring Boot REST API

[![CI](https://github.com/PoojaRaja146/MovieRecommendationAppBackend/actions/workflows/ci.yml/badge.svg)](https://github.com/PoojaRaja146/MovieRecommendationAppBackend/actions/workflows/ci.yml)

REST backend for a movie web application. It **recommends similar movies** and explains each recommendation,
and it manages **movies, actors, directors, genres and users**. Every change to the data is recorded in audit
tables by database triggers.

Built as a university project. The frontend lives in
[MovieRecommendationAppUI](https://github.com/PoojaRaja146/MovieRecommendationAppUI).

## Tech stack

- **Java 21**, **Spring Boot 3.1** (Spring Web, Spring Data JPA, Bean Validation, Spring AOP)
- **Hibernate 6** with **MySQL**
- **Flyway** for versioned database migrations
- **springdoc-openapi** for interactive API documentation (Swagger UI)
- **SLF4J / Logback** for logging

## Features

- **Movie recommendations**: for any movie, the API returns similar movies, best match first, each with a
  score and the reasons for it (see [How recommendations work](#how-recommendations-work))
- **REST API with full CRUD** for movies, actors, directors, genres and users
- **Relationship queries**: list all movies for a given actor, director or genre
- **Audit trail in the database**: Flyway migrations create an audit table per entity and MySQL triggers that
  record every `INSERT`, `UPDATE` and `DELETE`, with the old and new values, the time and the database user
- **Transaction logging with AOP**: an aspect logs when `@Transactional` methods start, commit or roll back,
  including the error that caused a rollback
- **API documentation**: OpenAPI annotations, served through Swagger UI
- **Automated tests** (JUnit 5, Mockito, MockMvc), run by GitHub Actions on every push

## API overview

Base URL: `http://localhost:8086/api/v1`

| Resource | Endpoints |
|---|---|
| Movies | `GET /movies/all`, `GET /movies/{id}`, `POST /movies/add`, `PUT /movies/update/{id}`, `DELETE /movies/delete/{id}` |
| Actors | `GET /actors/all`, `GET /actors/{id}`, `POST /actors/add`, `PUT /actors/update/{id}`, `DELETE /actors/delete/{id}` |
| Directors | `GET /directors/all`, `GET /directors/{id}`, `POST /directors/add`, `PUT /directors/update/{id}`, `DELETE /directors/delete/{id}` |
| Genres | `GET /genres/all`, `GET /genres/{id}`, `POST /genres/add`, `PUT /genres/update/{id}`, `DELETE /genres/delete/{id}` |
| Users | `GET /users/all`, `GET /users/{id}`, `POST /users/add`, `PUT /users/update/{id}`, `DELETE /users/delete/{id}` |
| Browse | `GET /actors/{actorId}/movies`, `GET /directors/{directorId}/movies`, `GET /genres/{genreId}/movies` |
| Recommendations | `GET /movies/{id}/recommendations?limit=5` |

## How recommendations work

Recommendations are **content-based**: a movie is similar to another when they share attributes.

1. **Find candidates.** Only movies that share the genre, director, lead actor or language with the chosen movie
   are loaded, so the service never scans the whole catalogue.
2. **Score each candidate.** Every shared attribute adds points:

   | Shared attribute | Points |
   |---|---|
   | Genre | 3 |
   | Director | 2 |
   | Lead actor | 2 |
   | Language | 1 |
   | Age rating (G, PG, PG-13, R, NC-17) | 1 |

3. **Rank.** Highest score first; equal scores are ordered by name so results are stable. `limit` (1 to 20,
   default 5) caps the list.

Every result explains itself:

```json
[
  {
    "movieId": 2,
    "name": "Interstellar",
    "language": "English",
    "genre": "Drama",
    "score": 7,
    "reasons": [
      "Same genre: Drama",
      "Same director: Christopher Nolan",
      "Same language: English",
      "Same age rating: PG-13"
    ]
  }
]
```

An unknown movie returns `404`, and a `limit` outside 1 to 20 returns `400`.

The full, interactive documentation is available in Swagger UI once the service is running (see below).

## Running locally

**Prerequisites:** Java 21, Maven, MySQL 8

1. Create a MySQL database named `movies` and a user with access to it.
2. Set the database connection as environment variables (no credentials are stored in the code):

   | Variable | Required | Default |
   |---|---|---|
   | `DB_USERNAME` | yes | |
   | `DB_PASSWORD` | yes | |
   | `DB_URL` | no | `jdbc:mysql://localhost:3306/movies` |

   ```bash
   export DB_USERNAME=your_user
   export DB_PASSWORD=your_password
   ```

   In IntelliJ or Eclipse, add them to the run configuration's environment variables instead.
3. Start the service:

   ```bash
   mvn spring-boot:run
   ```

4. Open Swagger UI: <http://localhost:8086/api/v1/swagger-ui/index.html>

Flyway runs the migrations in `src/main/resources/db/migration` automatically on startup.

## Running the tests

```bash
mvn test
```

The tests need no database: the recommendation logic is tested with plain unit tests and Mockito, and the REST
endpoint with MockMvc. GitHub Actions runs them on every push (see the CI badge at the top).

## Project structure

```
src/main/java/sample/server/
├── application/   # JPA entities: Movie, Actor, Director, Genre, User, MovieMetaInfo
├── controller/    # REST controllers
├── repo/          # Spring Data JPA repositories
├── recommendation/ # similarity scoring, recommendation service and endpoint
├── aspect/        # AOP transaction logging
└── config/        # Web configuration (CORS for the frontend)
src/main/resources/
├── db/migration/  # Flyway migrations: audit tables and triggers
└── application.properties
```

## Possible improvements

- Add integration tests against a real MySQL database with Testcontainers
- Personalised recommendations based on what a user has watched or rated
