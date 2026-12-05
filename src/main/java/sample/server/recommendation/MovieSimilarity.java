package sample.server.recommendation;

import sample.server.application.Movie;

import java.util.List;

/** A candidate movie together with its similarity score and the reasons behind it. */
public record MovieSimilarity(Movie movie, int score, List<String> reasons) {
}
