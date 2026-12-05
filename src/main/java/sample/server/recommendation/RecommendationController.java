package sample.server.recommendation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class RecommendationController {

    static final int MAX_LIMIT = 20;

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @Operation(summary = "Recommend similar movies",
            description = "Returns movies similar to the given movie, best match first. Each result has a score "
                    + "and the reasons for it (same genre, director, lead actor, language or age rating).")
    @GetMapping("/movies/{id}/recommendations")
    public List<MovieRecommendation> recommendations(
            @PathVariable int id,
            @Parameter(description = "Maximum number of recommendations (1-20)")
            @RequestParam(defaultValue = "5") int limit) {
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "limit must be between 1 and " + MAX_LIMIT);
        }
        return recommendationService.recommendFor(id, limit);
    }
}
