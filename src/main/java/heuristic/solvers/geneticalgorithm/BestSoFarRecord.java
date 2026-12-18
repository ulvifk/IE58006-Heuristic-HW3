package heuristic.solvers.geneticalgorithm;

import lombok.Value;

/// One improvement of the best-so-far length.
@Value
public class BestSoFarRecord {

    int evaluationCount; // evaluations used when it was found; after the whole scan for a 2-opt step
    double length;
}
