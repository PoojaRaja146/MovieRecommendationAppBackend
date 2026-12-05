package sample.server.recommendation;

import sample.server.application.Movie;

import java.util.List;

/**
 * API response for one recommended movie. A dedicated response type keeps the JPA entity
 * (and its relationships) out of the JSON.
 */
public record MovieRecommendation(
        int movieId,
        String name,
        String language,
        String genre,
        int score,
        List<String> reasons) {

    static MovieRecommendation from(MovieSimilarity similarity) {
        Movie movie = similarity.movie();
        return new MovieRecommendation(
                movie.getId(),
                movie.getName(),
                movie.getLanguage(),
                movie.getGenre() != null ? movie.getGenre().getName() : null,
                similarity.score(),
                similarity.reasons());
    }
}
