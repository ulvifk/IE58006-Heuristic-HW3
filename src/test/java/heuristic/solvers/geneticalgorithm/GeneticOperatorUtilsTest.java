package heuristic.solvers.geneticalgorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import heuristic.model.data.ProblemDataParser;
import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GeneticOperatorUtilsTest {

    private static final Tour FIRST_PARENT =
            new Tour(List.of(0, 4, 1, 7, 3, 9, 2, 6, 8, 5, 15, 12, 18, 10, 16, 13, 11, 17, 14, 19));
    private static final Tour SECOND_PARENT =
            new Tour(List.of(0, 11, 5, 13, 2, 16, 14, 9, 15, 6, 10, 1, 4, 17, 7, 8, 18, 19, 3, 12));
    private static final Tour PART_A2_CHILD =
            new Tour(List.of(0, 11, 5, 13, 16, 14, 15, 10, 1, 4, 17, 7, 3, 9, 2, 6, 8, 18, 19, 12));

    // mu = 4: weights 4, 3, 2, 1 of 10, so cumulative probabilities 0.4, 0.7, 0.9, 1.0
    @ParameterizedTest
    @CsvSource({"0.0, 0", "0.38, 0", "0.4, 1", "0.69, 1", "0.86, 2", "0.9, 3", "0.999, 3"})
    void getRouletteIndexPicksTheFirstRankWhoseCumulativeProbabilityExceedsTheDraw(double u, int expectedIndex) {
        assertEquals(expectedIndex, GeneticOperatorUtils.getRouletteIndex(4, u));
    }

    @Test
    void buildOrderCrossoverChildReproducesPartA2() {
        var child = GeneticOperatorUtils.buildOrderCrossoverChild(FIRST_PARENT, SECOND_PARENT, 4, 8);

        assertEquals(PART_A2_CHILD, child);
    }

    // the segment starts the child, so a segment starting at position 1 needs no rotation
    @Test
    void buildOrderCrossoverChildKeepsTheSegmentAfterTheStartCity() {
        var child = GeneticOperatorUtils.buildOrderCrossoverChild(FIRST_PARENT, SECOND_PARENT, 1, 19);

        assertEquals(FIRST_PARENT, child);
    }

    @Test
    void buildSwappedTourReproducesPartA2() throws IOException {
        var distanceMatrix = ProblemDataParser.fromJson(Files.readString(Path.of("instances/tsp20.json")))
                .getDistanceMatrix();

        var mutated = GeneticOperatorUtils.buildSwappedTour(PART_A2_CHILD, 3, 12);

        assertEquals(
                List.of(0, 11, 5, 3, 16, 14, 15, 10, 1, 4, 17, 7, 13, 9, 2, 6, 8, 18, 19, 12), mutated.getCityIds());
        assertEquals(
                100.16, Solution.Factory.build(PART_A2_CHILD, distanceMatrix).getCost(), 1e-9);
        assertEquals(105.77, Solution.Factory.build(mutated, distanceMatrix).getCost(), 1e-9);
    }

    @Test
    void buildSwappedTourLeavesTheInputTourUnchanged() {
        GeneticOperatorUtils.buildSwappedTour(PART_A2_CHILD, 3, 12);

        assertEquals(13, PART_A2_CHILD.getCityIds().get(3));
    }
}
