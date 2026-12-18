package heuristic.solvers.geneticalgorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import heuristic.model.data.ProblemData;
import heuristic.model.data.ProblemDataParser;
import heuristic.model.solution.Solution;
import heuristic.solvers.SolverResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class GeneticAlgorithmSolverTest {

    private static final int BUDGET = 12_000;
    private static final double TOLERANCE = 1e-9;

    private ProblemData problemData;

    @BeforeEach
    void loadInstance() throws IOException {
        problemData = ProblemDataParser.fromJson(Files.readString(Path.of("instances/tsp20.json")));
    }

    @ParameterizedTest
    @EnumSource(GeneticAlgorithmVariant.class)
    void solveUsesExactlyTheBudget(GeneticAlgorithmVariant variant) {
        var result = solve(30, 0.10, variant, 0);

        assertEquals(BUDGET, result.getEvaluationCount());
        assertEquals(BUDGET, result.getGenerationLogs().getLast().getEvaluationCount());
        assertEquals(30 + result.getOffspringCount() + 170 * result.getLocalSearchScanCount(), BUDGET);
    }

    // 11,970 evaluations after the initial 30 make 399 full batches of 30 children
    @Test
    void plainRunEvaluatesTheInitialPopulationThenOneFullBatchPerGeneration() {
        var result = solve(30, 0.10, GeneticAlgorithmVariant.PLAIN, 0);

        var generationLogs = result.getGenerationLogs();
        assertEquals(400, generationLogs.size());
        for (var generationLog : generationLogs) {
            assertEquals(30 + 30 * generationLog.getGeneration(), generationLog.getEvaluationCount());
        }
        assertEquals(11_970, result.getOffspringCount());
        assertEquals(0, result.getLocalSearchScanCount());
    }

    // a fifth child gets no scan only once fewer than 170 evaluations remain
    @Test
    void memeticRunScansEveryFifthChildWhileTheBudgetAllows() {
        var result = solve(30, 0.10, GeneticAlgorithmVariant.MEMETIC, 0);

        var fifthChildCount = result.getOffspringCount() / 5;
        var skippedScanCount = fifthChildCount - result.getLocalSearchScanCount();
        assertTrue(skippedScanCount >= 0);
        assertTrue(skippedScanCount <= 170 / 5);
    }

    @ParameterizedTest
    @EnumSource(GeneticAlgorithmVariant.class)
    void bestSoFarStartsAtTheBaselineAndOnlyImproves(GeneticAlgorithmVariant variant) {
        var result = solve(30, 0.10, variant, 0);

        var records = result.getBestSoFarRecords();
        assertEquals(1, records.getFirst().getEvaluationCount());
        assertEquals(94.15, records.getFirst().getLength(), TOLERANCE);
        for (int index = 1; index < records.size(); index++) {
            assertTrue(records.get(index).getEvaluationCount()
                    >= records.get(index - 1).getEvaluationCount());
            assertTrue(records.get(index).getLength() < records.get(index - 1).getLength());
        }
        assertEquals(result.getBestSolution().getCost(), records.getLast().getLength());
    }

    // every variant keeps the best solution in the population, so the population's best never worsens
    @ParameterizedTest
    @EnumSource(GeneticAlgorithmVariant.class)
    void populationBestNeverWorsensAndEndsAtTheBestSoFar(GeneticAlgorithmVariant variant) {
        var result = solve(30, 0.10, variant, 0);

        var generationLogs = result.getGenerationLogs();
        for (int index = 1; index < generationLogs.size(); index++) {
            assertTrue(generationLogs.get(index).getBestLength()
                    <= generationLogs.get(index - 1).getBestLength() + TOLERANCE);
        }
        assertEquals(
                result.getBestSolution().getCost(), generationLogs.getLast().getBestLength(), TOLERANCE);
    }

    @ParameterizedTest
    @EnumSource(GeneticAlgorithmVariant.class)
    void bestSolutionStartsAtCityZeroAndHasItsTrueLength(GeneticAlgorithmVariant variant) {
        var best = solve(30, 0.10, variant, 0).getBestSolution();

        assertEquals(0, best.getTour().getCityIds().getFirst());
        assertEquals(
                Solution.Factory.build(best.getTour(), problemData.getDistanceMatrix())
                        .getCost(),
                best.getCost(),
                TOLERANCE);
    }

    // the parents alone are mu distinct cycles, so every pool has at least mu of them
    @Test
    void diversityControlledPopulationsHaveOnlyDistinctCycles() {
        var result = solve(30, 0.10, GeneticAlgorithmVariant.DIVERSITY_CONTROLLED, 0);

        for (var generationLog : result.getGenerationLogs()) {
            assertEquals(30, generationLog.getUniqueCycleCount());
        }
    }

    @Test
    void withoutMutationOrCrossoverEveryChildCopiesAParent() {
        var config = new GeneticAlgorithmSolver.Config(10, 0.0, 0.0, BUDGET, GeneticAlgorithmVariant.PLAIN, 0);
        var result = GeneticAlgorithmSolver.Factory.build(config, problemData).solve();

        var initialBestLength = result.getGenerationLogs().getFirst().getBestLength();
        assertEquals(initialBestLength, result.getBestSolution().getCost(), TOLERANCE);
    }

    @ParameterizedTest
    @EnumSource(GeneticAlgorithmVariant.class)
    void sameSeedGivesTheSameRun(GeneticAlgorithmVariant variant) {
        var first = solve(30, 0.10, variant, 3);
        var second = solve(30, 0.10, variant, 3);

        assertEquals(first.getGenerationLogs(), second.getGenerationLogs());
        assertEquals(first.getBestSoFarRecords(), second.getBestSoFarRecords());
        assertEquals(first.getBestSolution(), second.getBestSolution());
    }

    private SolverResult solve(
            int populationSize, double mutationProbability, GeneticAlgorithmVariant variant, long seed) {
        var config =
                new GeneticAlgorithmSolver.Config(populationSize, 0.90, mutationProbability, BUDGET, variant, seed);
        return GeneticAlgorithmSolver.Factory.build(config, problemData).solve();
    }
}
