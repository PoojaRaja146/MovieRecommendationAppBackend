package sample.server.recommendation;

import org.junit.jupiter.api.Test;
import sample.server.application.Movie;

import static org.assertj.core.api.Assertions.assertThat;
import static sample.server.recommendation.TestMovies.*;

class MovieSimilarityScorerTest {

    private final MovieSimilarityScorer scorer = new MovieSimilarityScorer();

    @Test
    void moviesWithNothingInCommonScoreZero() {
        Movie source = movie(1, "Inception", DRAMA, NOLAN, DICAPRIO, "English", "PG-13");
        Movie candidate = movie(2, "Lady Bird", COMEDY, GERWIG, RONAN, "French", "R");

        MovieSimilarity similarity = scorer.score(source, candidate);

        assertThat(similarity.score()).isZero();
        assertThat(similarity.reasons()).isEmpty();
    }

    @Test
    void eachSharedAttributeAddsItsWeightAndAReason() {
        Movie source = movie(1, "Inception", DRAMA, NOLAN, DICAPRIO, "English", "PG-13");
        Movie candidate = movie(2, "Interstellar", DRAMA, NOLAN, RONAN, "French", "R");

        MovieSimilarity similarity = scorer.score(source, candidate);

        assertThat(similarity.score())
                .isEqualTo(MovieSimilarityScorer.SAME_GENRE + MovieSimilarityScorer.SAME_DIRECTOR);
        assertThat(similarity.reasons())
                .containsExactly("Same genre: Drama", "Same director: Christopher Nolan");
    }

    @Test
    void movieSharingEverythingGetsTheMaximumScore() {
        Movie source = movie(1, "Inception", DRAMA, NOLAN, DICAPRIO, "English", "PG-13");
        Movie candidate = movie(2, "Shutter Island", DRAMA, NOLAN, DICAPRIO, "English", "PG-13");

        MovieSimilarity similarity = scorer.score(source, candidate);

        assertThat(similarity.score()).isEqualTo(9);
        assertThat(similarity.reasons()).containsExactly(
                "Same genre: Drama",
                "Same director: Christopher Nolan",
                "Same lead actor: Leonardo DiCaprio",
                "Same language: English",
                "Same age rating: PG-13");
    }

    @Test
    void languageAndAgeRatingAreComparedIgnoringCase() {
        Movie source = movie(1, "Inception", DRAMA, NOLAN, DICAPRIO, "english", "pg-13");
        Movie candidate = movie(2, "Lady Bird", COMEDY, GERWIG, RONAN, "English", "PG-13");

        MovieSimilarity similarity = scorer.score(source, candidate);

        assertThat(similarity.score())
                .isEqualTo(MovieSimilarityScorer.SAME_LANGUAGE + MovieSimilarityScorer.SAME_AGE_RATING);
    }

    @Test
    void missingAttributesAreNeverTreatedAsAMatch() {
        Movie source = movie(1, "Unknown A", null, null, null, null, null);
        Movie candidate = movie(2, "Unknown B", null, null, null, null, null);

        MovieSimilarity similarity = scorer.score(source, candidate);

        assertThat(similarity.score()).isZero();
        assertThat(similarity.reasons()).isEmpty();
    }
}
