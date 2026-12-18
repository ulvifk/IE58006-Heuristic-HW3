package heuristic.feasibility;

import static heuristic.feasibility.FeasibilityTestData.buildFeasibleSolution;
import static heuristic.feasibility.FeasibilityTestData.loadProblemData;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import heuristic.model.data.ProblemData;
import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import heuristic.solvers.geneticalgorithm.GeneticAlgorithmSolver;
import heuristic.solvers.geneticalgorithm.GeneticAlgorithmVariant;
import java.util.List;
import org.junit.jupiter.api.Test;

class FeasibilityValidationTest {

    private final ProblemData problemData = loadProblemData();

    @Test
    void acceptsTheBaselineTour() {
        assertDoesNotThrow(() -> FeasibilityValidation.validate(buildFeasibleSolution(problemData), problemData));
    }

    // memetic, so the best tour may come from a 2-opt step, whose cost is updated by the move delta only
    @Test
    void acceptsTheBestSolutionOfAMemeticRun() {
        var config = new GeneticAlgorithmSolver.Config(30, 0.90, 0.10, 12_000, GeneticAlgorithmVariant.MEMETIC, 0);
        var solution = GeneticAlgorithmSolver.Factory.build(config, problemData)
                .solve()
                .getBestSolution();

        assertDoesNotThrow(() -> FeasibilityValidation.validate(solution, problemData));
    }

    // violates the size, permutation, start city and cost checks; only the first one reports
    @Test
    void stopsAtTheFirstFailingCheck() {
        var solution = new Solution(new Tour(List.of(5, 5)), 0.0);

        var exception = assertThrows(
                IllegalArgumentException.class, () -> FeasibilityValidation.validate(solution, problemData));
        assertEquals("tour size: the tour visits 2 cities, the problem has 20", exception.getMessage());
    }
}
