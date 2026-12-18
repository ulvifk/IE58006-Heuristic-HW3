package heuristic;

import heuristic.experiments.ExperimentResult;
import heuristic.experiments.ExperimentResultParser;
import heuristic.experiments.ExperimentsConfigs;
import heuristic.experiments.TuningUtils;
import heuristic.feasibility.FeasibilityValidation;
import heuristic.model.data.ProblemData;
import heuristic.model.data.ProblemDataParser;
import heuristic.solvers.geneticalgorithm.GeneticAlgorithmSolver;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/// Runs every experiment and writes one JSON file per run to experiments/<experiment>/, for the analysis script.
/// Runs go one after another, so their runtimes are measured on an otherwise idle machine, and only after warm-up runs
/// have let the JIT compile the solver, so the first experiments are not timed on interpreted code.
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Main {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    private static final Path INSTANCE_PATH = Path.of("instances", "tsp20.json");
    private static final Path OUTPUT_DIRECTORY = Path.of("experiments");

    public static void main(String[] args) throws IOException {
        var problemData = ProblemDataParser.fromJson(Files.readString(INSTANCE_PATH));

        warmUp(problemData);

        runExperiment("baseline", ExperimentsConfigs.getBaselineConfigs(), problemData);
        var tuningResults =
                runExperiment("c1_parameter_tuning", ExperimentsConfigs.getParameterTuningConfigs(), problemData);

        var selectedSetting = TuningUtils.getSelectedSetting(tuningResults);
        LOGGER.info(
                "c1 selected mu = {}, pm = {}",
                selectedSetting.getPopulationSize(),
                selectedSetting.getMutationProbability());

        runExperiment(
                "c2_c3_variant_comparison",
                ExperimentsConfigs.getVariantComparisonConfigs(selectedSetting),
                problemData);
    }

    private static List<ExperimentResult> runExperiment(
            String experimentName, List<GeneticAlgorithmSolver.Config> configs, ProblemData problemData)
            throws IOException {
        var directory = OUTPUT_DIRECTORY.resolve(experimentName);
        Files.createDirectories(directory);

        var results = new ArrayList<ExperimentResult>();
        for (var config : configs) {
            var solverResult =
                    GeneticAlgorithmSolver.Factory.build(config, problemData).solve();
            FeasibilityValidation.validate(solverResult.getBestSolution(), problemData);
            for (var solution : solverResult.getFinalPopulation()) {
                FeasibilityValidation.validate(solution, problemData);
            }

            var result = new ExperimentResult(problemData, config, solverResult);
            Files.writeString(
                    directory.resolve(config.getConfigKey() + ".json"), ExperimentResultParser.toJson(result));
            results.add(result);
        }

        LOGGER.info("{}: {} runs written to {}", experimentName, configs.size(), directory);

        return results;
    }

    // results are discarded
    private static void warmUp(ProblemData problemData) {
        for (var config : ExperimentsConfigs.getWarmUpConfigs()) {
            GeneticAlgorithmSolver.Factory.build(config, problemData).solve();
        }
    }
}
