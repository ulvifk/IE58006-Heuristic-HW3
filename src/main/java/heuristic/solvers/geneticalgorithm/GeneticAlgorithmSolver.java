package heuristic.solvers.geneticalgorithm;

import static heuristic.Constants.ZERO_TOLERANCE;

import heuristic.localsearch.BestImprovementNeighborhood;
import heuristic.localsearch.TwoOptMove;
import heuristic.localsearch.TwoOptMoveGenerator;
import heuristic.model.data.DistanceMatrix;
import heuristic.model.data.ProblemData;
import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import heuristic.solvers.Solver;
import heuristic.solvers.SolverResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Value;

/// One genetic algorithm run on a budget of candidate evaluations; solve returns the best tour, one log per
/// generation and every best-so-far improvement. Call solve once per solver.
///
/// - initial population: the baseline tour, then mu - 1 random permutations of the other cities, each after the
///   start city
/// - each generation builds mu children, or fewer when the budget runs out, from parents that stay unchanged: two
///   parents by rank-based roulette, OX with probability pc (else a copy of the first parent), a swap mutation with
///   probability pm, and exactly one evaluation
/// - memetic variant: every fifth child, counted across generations, also gets one best-improvement 2-opt step,
///   charged as every 2-opt candidate; skipped when fewer evaluations than that remain
/// - survivors come from the ranked pool of parents and children, by the variant's survivor selection; the last
///   generation's partial batch still goes through survival
/// - random draws per child, in order: first parent, second parent, crossover, segment positions (crossover only),
///   mutation, swap positions (mutation only)
/// - the runtime leaves out the time spent on generation logs, whose pairwise diversity would otherwise dominate it
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class GeneticAlgorithmSolver implements Solver {

    private static final int LOCAL_SEARCH_CHILD_INTERVAL = 5; // memetic: every fifth child gets a 2-opt step

    private final Config config;
    private final Tour initialTour;
    private final DistanceMatrix distanceMatrix;
    private final SurvivorSelection survivorSelection;
    private final BestImprovementNeighborhood<TwoOptMove> localSearch;
    private final Random random;

    private List<Solution> population; // ranked by RankingUtils; [rank - 1] -> solution
    private Solution bestSoFar; // null until the first evaluation

    private int evaluationCount;
    private int offspringCount;
    private int localSearchScanCount;
    private long loggingNanos; // time spent in logGeneration, left out of the runtime

    private final List<GenerationLog> generationLogs = new ArrayList<>(); // [generation] -> population after it
    private final List<BestSoFarRecord> bestSoFarRecords = new ArrayList<>();

    @Override
    public SolverResult solve() {
        var startTime = System.nanoTime();

        initializePopulation();
        logGeneration(0);

        for (int generation = 1; evaluationCount < config.getEvaluationBudget(); generation++) {
            var children = buildChildren();
            selectSurvivors(children);
            logGeneration(generation);
        }

        var runtimeSeconds = (System.nanoTime() - startTime - loggingNanos) / 1e9;

        return new SolverResult(
                bestSoFar,
                population,
                generationLogs,
                bestSoFarRecords,
                evaluationCount,
                offspringCount,
                localSearchScanCount,
                runtimeSeconds);
    }

    private void initializePopulation() {
        var cityIds = initialTour.getCityIds();
        var startCityId = cityIds.getFirst();
        var otherCityIds = new ArrayList<>(cityIds.subList(1, cityIds.size()));
        Collections.sort(otherCityIds); // [1, 2, ..., 19], so the shuffles do not depend on the baseline order

        var initialPopulation = new ArrayList<Solution>();
        initialPopulation.add(evaluate(initialTour));
        while (initialPopulation.size() < config.getPopulationSize()) {
            var shuffledCityIds = new ArrayList<>(otherCityIds);
            Collections.shuffle(shuffledCityIds, random);
            shuffledCityIds.addFirst(startCityId);

            initialPopulation.add(evaluate(new Tour(shuffledCityIds)));
        }

        population = RankingUtils.rank(initialPopulation);
    }

    private List<Solution> buildChildren() {
        var children = new ArrayList<Solution>();
        while (canBuildChild(children)) {
            children.add(buildChild());
        }

        return children;
    }

    private boolean canBuildChild(List<Solution> children) {
        if (children.size() >= config.getPopulationSize()) return false;
        if (evaluationCount >= config.getEvaluationBudget()) return false;

        return true;
    }

    private Solution buildChild() {
        var firstParent = selectParent();
        var secondParent = selectParent();

        var tour = random.nextDouble() < config.getCrossoverProbability()
                ? crossover(firstParent.getTour(), secondParent.getTour())
                : firstParent.getTour();
        if (random.nextDouble() < config.getMutationProbability()) {
            tour = mutate(tour);
        }

        var child = evaluate(tour);
        offspringCount++;
        if (!isLocalSearchDue()) return child;

        return improveByLocalSearch(child);
    }

    private Solution selectParent() {
        var index = GeneticOperatorUtils.getRouletteIndex(population.size(), random.nextDouble());
        return population.get(index);
    }

    private Tour crossover(Tour firstParent, Tour secondParent) {
        var positions = drawDistinctNonzeroPositions();
        return GeneticOperatorUtils.buildOrderCrossoverChild(firstParent, secondParent, positions[0], positions[1]);
    }

    private Tour mutate(Tour tour) {
        var positions = drawDistinctNonzeroPositions();
        return GeneticOperatorUtils.buildSwappedTour(tour, positions[0], positions[1]);
    }

    // two distinct positions, uniform over 1..last and sorted; position 0 holds the start city
    private int[] drawDistinctNonzeroPositions() {
        var cityCount = initialTour.getCityIds().size();
        var first = random.nextInt(1, cityCount);
        var second = random.nextInt(1, cityCount - 1);
        if (second >= first) {
            second++;
        }

        return new int[] {Math.min(first, second), Math.max(first, second)};
    }

    private boolean isLocalSearchDue() {
        if (config.getVariant() != GeneticAlgorithmVariant.MEMETIC) return false;
        if (offspringCount % LOCAL_SEARCH_CHILD_INTERVAL != 0) return false;
        if (config.getEvaluationBudget() - evaluationCount < getTwoOptCandidateCount()) return false;

        return true;
    }

    // one scan charges every candidate, whether or not a move is applied; applying it costs nothing extra
    private Solution improveByLocalSearch(Solution child) {
        var improved = localSearch.improve(child);
        evaluationCount += getTwoOptCandidateCount();
        localSearchScanCount++;
        updateBestSoFar(improved);

        return improved;
    }

    /// The valid 2-opt moves of an n-city tour, n (n - 3) / 2: pairs of non-adjacent edges; e.g. 20 cities -> 170.
    private int getTwoOptCandidateCount() {
        var cityCount = initialTour.getCityIds().size();
        return cityCount * (cityCount - 3) / 2;
    }

    // parents first, so a parent beats an identical child on the input-order tie rule
    private void selectSurvivors(List<Solution> children) {
        var pool = new ArrayList<>(population);
        pool.addAll(children);

        population = survivorSelection.selectSurvivors(RankingUtils.rank(pool), config.getPopulationSize());
    }

    private Solution evaluate(Tour tour) {
        var solution = Solution.Factory.build(tour, distanceMatrix);
        evaluationCount++;
        updateBestSoFar(solution);

        return solution;
    }

    private void updateBestSoFar(Solution solution) {
        if (!isNewBestSoFar(solution)) return;

        bestSoFar = solution;
        bestSoFarRecords.add(new BestSoFarRecord(evaluationCount, solution.getCost()));
    }

    private boolean isNewBestSoFar(Solution solution) {
        if (bestSoFar == null) return true;

        return solution.getCost() < bestSoFar.getCost() - ZERO_TOLERANCE;
    }

    private void logGeneration(int generation) {
        var startTime = System.nanoTime();

        var meanLength =
                population.stream().mapToDouble(Solution::getCost).average().orElseThrow();

        generationLogs.add(new GenerationLog(
                generation,
                evaluationCount,
                population.getFirst().getCost(),
                meanLength,
                population.getLast().getCost(),
                CycleUtils.getUniqueCycleCount(population),
                CycleUtils.getAverageEdgeDiversity(population)));

        loggingNanos += System.nanoTime() - startTime;
    }

    @Value
    public static class Config {

        int populationSize; // mu
        double crossoverProbability; // pc
        double mutationProbability; // pm, per child
        int evaluationBudget; // B, including the mu initial tours

        GeneticAlgorithmVariant variant;
        long seed;

        // the parameters that differ between experiment runs; e.g. plain_mu-30_pm-0.10_seed-0
        public String getConfigKey() {
            return String.format(
                    Locale.ROOT,
                    "%s_mu-%d_pm-%.2f_seed-%d",
                    variant.name().toLowerCase(Locale.ROOT),
                    populationSize,
                    mutationProbability,
                    seed);
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Factory {

        /// Builds a run that starts its population from the instance's baseline tour.
        public static GeneticAlgorithmSolver build(Config config, ProblemData problemData) {
            var distanceMatrix = problemData.getDistanceMatrix();

            return new GeneticAlgorithmSolver(
                    config,
                    problemData.getInitialTour(),
                    distanceMatrix,
                    buildSurvivorSelection(config.getVariant()),
                    new BestImprovementNeighborhood<>(new TwoOptMoveGenerator(distanceMatrix)),
                    new Random(config.getSeed()));
        }

        private static SurvivorSelection buildSurvivorSelection(GeneticAlgorithmVariant variant) {
            return switch (variant) {
                case PLAIN, MEMETIC -> new ElitistSurvivorSelection();
                case DIVERSITY_CONTROLLED -> new DistinctCycleSurvivorSelection();
            };
        }
    }
}
