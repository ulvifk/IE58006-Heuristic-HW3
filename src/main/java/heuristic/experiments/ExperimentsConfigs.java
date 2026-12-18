package heuristic.experiments;

import heuristic.solvers.geneticalgorithm.GeneticAlgorithmSolver;
import heuristic.solvers.geneticalgorithm.GeneticAlgorithmVariant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/// The runs of each experiment, all with pc = 0.90 and a budget of B = 12,000 candidate evaluations.
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExperimentsConfigs {

    private static final double CROSSOVER_PROBABILITY = 0.90;
    private static final int EVALUATION_BUDGET = 12_000;

    /// B3: plain GA, mu = 30, pm = 0.10, seed 0; 1 run.
    public static List<GeneticAlgorithmSolver.Config> getBaselineConfigs() {
        return List.of(buildConfig(new ParameterSetting(30, 0.10), GeneticAlgorithmVariant.PLAIN, 0));
    }

    /// C1: plain GA, mu in {10, 30, 60} x pm in {0, 0.10, 0.30} x seeds 0..9; 90 runs, ordered by mu, pm, seed.
    public static List<GeneticAlgorithmSolver.Config> getParameterTuningConfigs() {
        var populationSizes = List.of(10, 30, 60);
        var mutationProbabilities = List.of(0.0, 0.10, 0.30);

        var configs = new ArrayList<GeneticAlgorithmSolver.Config>();
        for (var populationSize : populationSizes) {
            for (var mutationProbability : mutationProbabilities) {
                var setting = new ParameterSetting(populationSize, mutationProbability);
                configs.addAll(buildSeedConfigs(setting, GeneticAlgorithmVariant.PLAIN, 0, 10));
            }
        }

        return configs;
    }

    /// C2 and C3: plain, diversity-controlled and memetic GA with the C1-selected setting, seeds 10..19; 30 runs.
    public static List<GeneticAlgorithmSolver.Config> getVariantComparisonConfigs(ParameterSetting selectedSetting) {
        var configs = new ArrayList<GeneticAlgorithmSolver.Config>();
        for (var variant : GeneticAlgorithmVariant.values()) {
            configs.addAll(buildSeedConfigs(selectedSetting, variant, 10, 20));
        }

        return configs;
    }

    /// Warm-up before timed runs: every variant with mu = 30, pm = 0.10, seeds 0..9; 30 runs.
    public static List<GeneticAlgorithmSolver.Config> getWarmUpConfigs() {
        var configs = new ArrayList<GeneticAlgorithmSolver.Config>();
        for (var variant : GeneticAlgorithmVariant.values()) {
            configs.addAll(buildSeedConfigs(new ParameterSetting(30, 0.10), variant, 0, 10));
        }

        return configs;
    }

    // one config per seed in firstSeed..endSeed - 1
    private static List<GeneticAlgorithmSolver.Config> buildSeedConfigs(
            ParameterSetting setting, GeneticAlgorithmVariant variant, long firstSeed, long endSeed) {
        var configs = new ArrayList<GeneticAlgorithmSolver.Config>();
        for (var seed = firstSeed; seed < endSeed; seed++) {
            configs.add(buildConfig(setting, variant, seed));
        }

        return configs;
    }

    private static GeneticAlgorithmSolver.Config buildConfig(
            ParameterSetting setting, GeneticAlgorithmVariant variant, long seed) {
        return new GeneticAlgorithmSolver.Config(
                setting.getPopulationSize(),
                CROSSOVER_PROBABILITY,
                setting.getMutationProbability(),
                EVALUATION_BUDGET,
                variant,
                seed);
    }
}
