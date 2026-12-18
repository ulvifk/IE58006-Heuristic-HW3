package heuristic.experiments;

import lombok.Value;

/// One C1 grid point; the frozen setting of the C2 and C3 comparisons.
@Value
public class ParameterSetting {

    int populationSize; // mu
    double mutationProbability; // pm
}
