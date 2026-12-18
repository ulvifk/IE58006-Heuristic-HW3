package heuristic.solvers.geneticalgorithm;

import lombok.Value;

/// The population after one generation's survivor selection.
@Value
public class GenerationLog {

    int generation; // 0 for the initial population
    int evaluationCount; // candidate evaluations used so far

    double bestLength;
    double meanLength;
    double worstLength;

    int uniqueCycleCount;
    double averageEdgeDiversity; // mean D(s, t) over all population pairs
}
