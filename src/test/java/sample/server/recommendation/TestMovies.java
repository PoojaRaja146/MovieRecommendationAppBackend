package sample.server.recommendation;

import sample.server.application.Actor;
import sample.server.application.Director;
import sample.server.application.Genre;
import sample.server.application.Movie;
import sample.server.application.MovieMetaInfo;

/** Small builders for test data, so each test reads like a description of the movies involved. */
final class TestMovies {

    static final Genre DRAMA = genre(1, "Drama");
    static final Genre COMEDY = genre(2, "Comedy");
    static final Director NOLAN = director(1, "Christopher", "Nolan");
    static final Director GERWIG = director(2, "Greta", "Gerwig");
    static final Actor DICAPRIO = actor(1, "Leonardo", "DiCaprio");
    static final Actor RONAN = actor(2, "Saoirse", "Ronan");

    private TestMovies() {
    }

    static Movie movie(int id, String name, Genre genre, Director director, Actor actor, String language, String rating) {
        Movie movie = new Movie();
        movie.setId(id);
        movie.setName(name);
        movie.setGenre(genre);
        movie.setDirector(director);
        movie.setActor(actor);
        movie.setLanguage(language);
        if (rating != null) {
            MovieMetaInfo metaInfo = new MovieMetaInfo();
            metaInfo.setRating(rating);
            movie.setMetaInfo(metaInfo);
        }
        return movie;
    }

    static Genre genre(int id, String name) {
        Genre genre = new Genre();
        genre.setId(id);
        genre.setName(name);
        return genre;
    }

    static Director director(int id, String firstName, String lastName) {
        Director director = new Director();
        director.setId(id);
        director.setFirstName(firstName);
        director.setLastName(lastName);
        return director;
    }

    static Actor actor(int id, String firstName, String lastName) {
        Actor actor = new Actor();
        actor.setId(id);
        actor.setFirstName(firstName);
        actor.setLastName(lastName);
        return actor;
    }
}
