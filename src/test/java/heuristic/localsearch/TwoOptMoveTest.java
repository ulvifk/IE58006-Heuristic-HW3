package heuristic.localsearch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import heuristic.model.data.ProblemData;
import heuristic.model.data.ProblemDataParser;
import heuristic.model.solution.Solution;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TwoOptMoveTest {

    private static final double TOLERANCE = 1e-9;

    private ProblemData problemData;
    private Solution baselineSolution;

    @BeforeEach
    void loadBaseline() throws IOException {
        problemData = ProblemDataParser.fromJson(Files.readString(Path.of("instances/tsp20.json")));
        baselineSolution = Solution.Factory.build(problemData.getInitialTour(), problemData.getDistanceMatrix());
    }

    @Test
    void applyReversesTheSubpathAndUpdatesTheCostByTheDelta() {
        var move = new TwoOptMove(baselineSolution, problemData.getDistanceMatrix(), 1, 9);

        var solution = move.apply();

        assertEquals(
                List.of(0, 4, 5, 8, 6, 2, 9, 3, 7, 1, 15, 12, 18, 10, 16, 13, 11, 17, 14, 19),
                solution.getTour().getCityIds());
        assertEquals(95.30, solution.getCost(), TOLERANCE);
        assertEquals(getTrueCost(solution), solution.getCost(), TOLERANCE);
    }

    @Test
    void applyWrapsTheSecondEdgeToTheFirstCityAtTheLastPosition() {
        var solution = new TwoOptMove(baselineSolution, problemData.getDistanceMatrix(), 3, 19).apply();

        assertEquals(0, solution.getTour().getCityIds().getFirst());
        assertEquals(getTrueCost(solution), solution.getCost(), TOLERANCE);
    }

    @Test
    void isFeasibleOnlyForMovesThatChangeTheTour() {
        var distanceMatrix = problemData.getDistanceMatrix();

        assertTrue(new TwoOptMove(baselineSolution, distanceMatrix, 1, 9).isFeasible());
        assertTrue(new TwoOptMove(baselineSolution, distanceMatrix, 0, 18).isFeasible());
        assertFalse(new TwoOptMove(baselineSolution, distanceMatrix, 4, 5).isFeasible());
        assertFalse(new TwoOptMove(baselineSolution, distanceMatrix, 0, 19).isFeasible());
    }

    private double getTrueCost(Solution solution) {
        return Solution.Factory.build(solution.getTour(), problemData.getDistanceMatrix())
                .getCost();
    }
}
