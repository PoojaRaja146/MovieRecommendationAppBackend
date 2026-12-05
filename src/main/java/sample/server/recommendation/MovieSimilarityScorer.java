package sample.server.recommendation;

import org.springframework.stereotype.Component;
import sample.server.application.Actor;
import sample.server.application.Director;
import sample.server.application.Movie;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Scores how similar a candidate movie is to a source movie, based on the attributes they share.
 * Every point comes with a human-readable reason, so a recommendation can always be explained.
 */
@Component
public class MovieSimilarityScorer {

    static final int SAME_GENRE = 3;
    static final int SAME_DIRECTOR = 2;
    static final int SAME_LEAD_ACTOR = 2;
    static final int SAME_LANGUAGE = 1;
    static final int SAME_AGE_RATING = 1;

    public MovieSimilarity score(Movie source, Movie candidate) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        if (sameId(source.getGenreId(), candidate.getGenreId())) {
            score += SAME_GENRE;
            reasons.add("Same genre: " + candidate.getGenre().getName());
        }
        if (sameId(source.getDirectorId(), candidate.getDirectorId())) {
            score += SAME_DIRECTOR;
            reasons.add("Same director: " + fullName(candidate.getDirector()));
        }
        if (sameId(source.getActorId(), candidate.getActorId())) {
            score += SAME_LEAD_ACTOR;
            reasons.add("Same lead actor: " + fullName(candidate.getActor()));
        }
        if (sameText(source.getLanguage(), candidate.getLanguage())) {
            score += SAME_LANGUAGE;
            reasons.add("Same language: " + candidate.getLanguage());
        }
        String sourceRating = ageRating(source);
        if (sameText(sourceRating, ageRating(candidate))) {
            score += SAME_AGE_RATING;
            reasons.add("Same age rating: " + sourceRating);
        }
        return new MovieSimilarity(candidate, score, List.copyOf(reasons));
    }

    private static boolean sameId(Integer a, Integer b) {
        return a != null && Objects.equals(a, b);
    }

    private static boolean sameText(String a, String b) {
        return a != null && !a.isBlank() && a.equalsIgnoreCase(b);
    }

    private static String ageRating(Movie movie) {
        return movie.getMetaInfo() != null ? movie.getMetaInfo().getRating() : null;
    }

    private static String fullName(Director director) {
        return (director.getFirstName() + " " + director.getLastName()).trim();
    }

    private static String fullName(Actor actor) {
        return (actor.getFirstName() + " " + actor.getLastName()).trim();
    }
}
