package heuristic.solvers.geneticalgorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import java.util.List;
import org.junit.jupiter.api.Test;

class CycleUtilsTest {

    private static final Tour CYCLE = new Tour(List.of(0, 1, 2, 3)); // edges {0,1}, {1,2}, {2,3}, {0,3}
    private static final Tour OTHER_CYCLE = new Tour(List.of(0, 2, 1, 3)); // shares {1,2} and {0,3} with CYCLE

    @Test
    void getEdgeSetIgnoresRotationAndReversal() {
        var rotated = new Tour(List.of(2, 3, 0, 1));
        var reversed = new Tour(List.of(0, 3, 2, 1));

        assertEquals(CycleUtils.getEdgeSet(CYCLE), CycleUtils.getEdgeSet(rotated));
        assertEquals(CycleUtils.getEdgeSet(CYCLE), CycleUtils.getEdgeSet(reversed));
        assertNotEquals(CycleUtils.getEdgeSet(CYCLE), CycleUtils.getEdgeSet(OTHER_CYCLE));
    }

    @Test
    void getEdgeSetIncludesTheClosingEdge() {
        assertEquals(4, CycleUtils.getEdgeSet(CYCLE).cardinality());
        assertTrue(CycleUtils.getEdgeSet(CYCLE).get(3)); // {0, 3} -> 0 * 4 + 3
    }

    @Test
    void getUniqueCycleCountCountsRotationsAndReversalsOnce() {
        var solutions =
                List.of(buildSolution(CYCLE), buildSolution(new Tour(List.of(0, 3, 2, 1))), buildSolution(OTHER_CYCLE));

        assertEquals(2, CycleUtils.getUniqueCycleCount(solutions));
    }

    // pairs: (CYCLE, CYCLE) -> 0, twice (CYCLE, OTHER_CYCLE) -> 1 - 2/4 = 0.5; mean 1/3
    @Test
    void getAverageEdgeDiversityAveragesOverAllPairsIncludingDuplicates() {
        var solutions = List.of(buildSolution(CYCLE), buildSolution(CYCLE), buildSolution(OTHER_CYCLE));

        assertEquals(1.0 / 3.0, CycleUtils.getAverageEdgeDiversity(solutions), 1e-12);
    }

    private static Solution buildSolution(Tour tour) {
        return new Solution(tour, 0.0);
    }
}
