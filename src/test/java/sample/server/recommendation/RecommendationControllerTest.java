package sample.server.recommendation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecommendationController.class)
class RecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecommendationService recommendationService;

    @Test
    void returnsRecommendationsWithScoreAndReasons() throws Exception {
        when(recommendationService.recommendFor(1, 5)).thenReturn(List.of(
                new MovieRecommendation(2, "Interstellar", "English", "Drama", 7,
                        List.of("Same genre: Drama", "Same director: Christopher Nolan"))));

        mockMvc.perform(get("/movies/1/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].movieId").value(2))
                .andExpect(jsonPath("$[0].name").value("Interstellar"))
                .andExpect(jsonPath("$[0].score").value(7))
                .andExpect(jsonPath("$[0].reasons[1]").value("Same director: Christopher Nolan"));
    }

    @Test
    void usesTheRequestedLimit() throws Exception {
        when(recommendationService.recommendFor(1, 3)).thenReturn(List.of());

        mockMvc.perform(get("/movies/1/recommendations").param("limit", "3"))
                .andExpect(status().isOk());

        verify(recommendationService).recommendFor(1, 3);
    }

    @Test
    void rejectsALimitOutsideTheAllowedRange() throws Exception {
        mockMvc.perform(get("/movies/1/recommendations").param("limit", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/movies/1/recommendations").param("limit", "21"))
                .andExpect(status().isBadRequest());

        verify(recommendationService, never()).recommendFor(anyInt(), anyInt());
    }

    @Test
    void unknownMovieReturns404() throws Exception {
        when(recommendationService.recommendFor(99, 5)).thenThrow(new MovieNotFoundException(99));

        mockMvc.perform(get("/movies/99/recommendations"))
                .andExpect(status().isNotFound());
    }
}
