package heuristic.solvers.geneticalgorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import java.util.List;
import org.junit.jupiter.api.Test;

class DistinctCycleSurvivorSelectionTest {

    private static final Solution BEST_A = new Solution(new Tour(List.of(0, 1, 2, 3)), 1.0);
    private static final Solution OTHER_A = new Solution(new Tour(List.of(0, 3, 2, 1)), 2.0); // BEST_A reversed
    private static final Solution B = new Solution(new Tour(List.of(0, 2, 1, 3)), 3.0);
    private static final Solution C = new Solution(new Tour(List.of(0, 1, 3, 2)), 4.0);

    private static final List<Solution> RANKED_POOL = List.of(BEST_A, OTHER_A, B, C);

    @Test
    void selectSurvivorsKeepsTheBestSolutionOfEachCycle() {
        var survivors = new DistinctCycleSurvivorSelection().selectSurvivors(RANKED_POOL, 3);

        assertEquals(List.of(BEST_A, B, C), survivors);
    }

    @Test
    void selectSurvivorsFillsWithDuplicatesWhenTooFewCyclesExist() {
        var survivors = new DistinctCycleSurvivorSelection().selectSurvivors(RANKED_POOL, 4);

        assertEquals(RANKED_POOL, survivors);
    }

    @Test
    void selectSurvivorsStopsAtThePopulationSize() {
        var survivors = new DistinctCycleSurvivorSelection().selectSurvivors(RANKED_POOL, 2);

        assertEquals(List.of(BEST_A, B), survivors);
    }
}
