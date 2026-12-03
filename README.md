# Movie Catalogue Service: Spring Boot REST API

REST backend for a movie catalogue web application. It manages **movies, actors, directors, genres and users**,
and lets clients browse movies by actor, director or genre. Every change to the data is recorded in audit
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

- **REST API with full CRUD** for movies, actors, directors, genres and users
- **Relationship queries**: list all movies for a given actor, director or genre
- **Audit trail in the database**: Flyway migrations create an audit table per entity and MySQL triggers that
  record every `INSERT`, `UPDATE` and `DELETE`, with the old and new values, the time and the database user
- **Transaction logging with AOP**: an aspect logs when `@Transactional` methods start, commit or roll back,
  including the error that caused a rollback
- **API documentation**: OpenAPI annotations, served through Swagger UI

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

## Project structure

```
src/main/java/sample/server/
├── application/   # JPA entities: Movie, Actor, Director, Genre, User, MovieMetaInfo
├── controller/    # REST controllers
├── repo/          # Spring Data JPA repositories
├── aspect/        # AOP transaction logging
└── config/        # Web configuration (CORS for the frontend)
src/main/resources/
├── db/migration/  # Flyway migrations: audit tables and triggers
└── application.properties
```

## Possible improvements

- Add automated tests (unit tests for controllers, integration tests with Testcontainers)
- Add a recommendation feature on top of the catalogue data (for example, by shared genre, director or actor)
