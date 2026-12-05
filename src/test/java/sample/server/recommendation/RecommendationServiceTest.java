package sample.server.recommendation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sample.server.application.Movie;
import sample.server.controller.MovieRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static sample.server.recommendation.TestMovies.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private MovieRepository movieRepository;

    private RecommendationService service() {
        return new RecommendationService(movieRepository, new MovieSimilarityScorer());
    }

    private final Movie inception = movie(1, "Inception", DRAMA, NOLAN, DICAPRIO, "English", "PG-13");
    private final Movie interstellar = movie(2, "Interstellar", DRAMA, NOLAN, RONAN, "English", "PG-13");
    private final Movie shutterIsland = movie(3, "Shutter Island", DRAMA, GERWIG, DICAPRIO, "English", "R");
    private final Movie ladyBird = movie(4, "Lady Bird", COMEDY, GERWIG, RONAN, "English", "R");

    private void givenCandidates(List<Movie> byGenre, List<Movie> byDirector, List<Movie> byActor, List<Movie> byLanguage) {
        when(movieRepository.findById(1)).thenReturn(Optional.of(inception));
        when(movieRepository.findByGenre_Id(DRAMA.getId())).thenReturn(byGenre);
        when(movieRepository.findByDirector_Id(NOLAN.getId())).thenReturn(byDirector);
        when(movieRepository.findByActor_Id(DICAPRIO.getId())).thenReturn(byActor);
        when(movieRepository.findByLanguageIgnoreCase("English")).thenReturn(byLanguage);
    }

    @Test
    void unknownMovieIsReportedAsNotFound() {
        when(movieRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().recommendFor(99, 5))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void bestMatchesComeFirstAndTheMovieItselfIsExcluded() {
        givenCandidates(
                List.of(inception, interstellar, shutterIsland),
                List.of(inception, interstellar),
                List.of(inception, shutterIsland),
                List.of(inception, interstellar, shutterIsland, ladyBird));

        List<MovieRecommendation> result = service().recommendFor(1, 5);

        // Interstellar: genre + director + language + age rating = 7
        // Shutter Island: genre + lead actor + language = 6
        // Lady Bird: language only = 1
        assertThat(result).extracting(MovieRecommendation::name)
                .containsExactly("Interstellar", "Shutter Island", "Lady Bird");
        assertThat(result).extracting(MovieRecommendation::score)
                .containsExactly(7, 6, 1);
    }

    @Test
    void aMovieFoundByMoreThanOneAttributeIsRecommendedOnlyOnce() {
        givenCandidates(List.of(interstellar), List.of(interstellar), List.of(), List.of(interstellar));

        List<MovieRecommendation> result = service().recommendFor(1, 5);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).reasons()).contains("Same genre: Drama", "Same director: Christopher Nolan");
    }

    @Test
    void resultIsCutToTheRequestedLimit() {
        givenCandidates(List.of(interstellar, shutterIsland), List.of(), List.of(), List.of(ladyBird));

        List<MovieRecommendation> result = service().recommendFor(1, 2);

        assertThat(result).extracting(MovieRecommendation::name)
                .containsExactly("Interstellar", "Shutter Island");
    }

    @Test
    void moviesWithTheSameScoreAreOrderedByName() {
        Movie zodiac = movie(5, "Zodiac", COMEDY, GERWIG, RONAN, "English", "R");
        Movie amelie = movie(6, "Amelie", COMEDY, GERWIG, RONAN, "English", "R");
        givenCandidates(List.of(), List.of(), List.of(), List.of(zodiac, amelie));

        List<MovieRecommendation> result = service().recommendFor(1, 5);

        assertThat(result).extracting(MovieRecommendation::name).containsExactly("Amelie", "Zodiac");
    }
}
