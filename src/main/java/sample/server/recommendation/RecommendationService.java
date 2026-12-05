package sample.server.recommendation;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sample.server.application.Movie;
import sample.server.controller.MovieRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Recommends movies similar to a given movie (content-based filtering).
 *
 * <p>Only movies that share at least a genre, director, lead actor or language are loaded as
 * candidates, instead of scanning the whole catalogue. Each candidate is scored by
 * {@link MovieSimilarityScorer}; the best matches come first, ties are broken by name so the
 * order is stable.
 */
@Service
public class RecommendationService {

    private static final Comparator<MovieSimilarity> BEST_FIRST = Comparator
            .comparingInt(MovieSimilarity::score).reversed()
            .thenComparing(s -> s.movie().getName(), Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

    private final MovieRepository movieRepository;
    private final MovieSimilarityScorer scorer;

    public RecommendationService(MovieRepository movieRepository, MovieSimilarityScorer scorer) {
        this.movieRepository = movieRepository;
        this.scorer = scorer;
    }

    @Transactional(readOnly = true)
    public List<MovieRecommendation> recommendFor(int movieId, int limit) {
        Movie source = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        return findCandidates(source).stream()
                .map(candidate -> scorer.score(source, candidate))
                .filter(similarity -> similarity.score() > 0)
                .sorted(BEST_FIRST)
                .limit(limit)
                .map(MovieRecommendation::from)
                .toList();
    }

    private List<Movie> findCandidates(Movie source) {
        Map<Integer, Movie> candidates = new LinkedHashMap<>();
        if (source.getGenreId() != null) {
            addAll(candidates, movieRepository.findByGenre_Id(source.getGenreId()));
        }
        if (source.getDirectorId() != null) {
            addAll(candidates, movieRepository.findByDirector_Id(source.getDirectorId()));
        }
        if (source.getActorId() != null) {
            addAll(candidates, movieRepository.findByActor_Id(source.getActorId()));
        }
        if (source.getLanguage() != null && !source.getLanguage().isBlank()) {
            addAll(candidates, movieRepository.findByLanguageIgnoreCase(source.getLanguage()));
        }
        candidates.remove(source.getId());
        return List.copyOf(candidates.values());
    }

    private static void addAll(Map<Integer, Movie> candidates, List<Movie> movies) {
        movies.forEach(movie -> candidates.putIfAbsent(movie.getId(), movie));
    }
}
