package heuristic.solvers;

import heuristic.model.solution.Solution;
import heuristic.solvers.geneticalgorithm.BestSoFarRecord;
import heuristic.solvers.geneticalgorithm.GenerationLog;
import java.util.List;
import lombok.Value;

/// What a solver hands back after one run.
@Value
public class SolverResult {

    Solution bestSolution;
    List<Solution> finalPopulation; // ranked; [rank - 1] -> solution
    List<GenerationLog> generationLogs; // [generation] -> population after it; [0] -> the initial population
    List<BestSoFarRecord> bestSoFarRecords; // every best-so-far improvement, by increasing evaluation count

    int evaluationCount;
    int offspringCount; // children generated and evaluated
    int localSearchScanCount; // full 2-opt scans, each charged as every 2-opt candidate
    double runtimeSeconds; // the search alone, without the generation logs
}
