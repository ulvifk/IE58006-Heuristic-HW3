package heuristic.experiments;

import static org.junit.jupiter.api.Assertions.assertEquals;

import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import heuristic.solvers.SolverResult;
import heuristic.solvers.geneticalgorithm.GeneticAlgorithmSolver;
import heuristic.solvers.geneticalgorithm.GeneticAlgorithmVariant;
import java.util.List;
import org.junit.jupiter.api.Test;

class TuningUtilsTest {

    @Test
    void getSelectedSettingPicksTheSmallestMeanBestLength() {
        var results = List.of(
                buildResult(10, 0.0, 40.0),
                buildResult(10, 0.0, 44.0), // mean 42
                buildResult(30, 0.10, 41.0),
                buildResult(30, 0.10, 42.0)); // mean 41.5

        assertEquals(new ParameterSetting(30, 0.10), TuningUtils.getSelectedSetting(results));
    }

    @Test
    void getSelectedSettingBreaksTiesBySmallerPopulationThenSmallerMutationProbability() {
        var results = List.of(
                buildResult(60, 0.0, 41.0),
                buildResult(10, 0.30, 41.0),
                buildResult(10, 0.10, 41.0),
                buildResult(30, 0.0, 41.0));

        assertEquals(new ParameterSetting(10, 0.10), TuningUtils.getSelectedSetting(results));
    }

    private static ExperimentResult buildResult(int populationSize, double mutationProbability, double bestLength) {
        var config = new GeneticAlgorithmSolver.Config(
                populationSize, 0.90, mutationProbability, 12_000, GeneticAlgorithmVariant.PLAIN, 0);
        var bestSolution = new Solution(new Tour(List.of()), bestLength);
        var solverResult = new SolverResult(bestSolution, List.of(), List.of(), List.of(), 0, 0, 0, 0.0);

        return new ExperimentResult(null, config, solverResult);
    }
}
