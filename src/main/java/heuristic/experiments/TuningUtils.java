package heuristic.experiments;

import static heuristic.Constants.ZERO_TOLERANCE;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TuningUtils {

    /// C1 selection: the setting with the smallest mean final best length over its seeds; means within the tolerance
    /// count as equal and go to the smaller mu, then the smaller pm.
    public static ParameterSetting getSelectedSetting(List<ExperimentResult> tuningResults) {
        var meanBestLengths = getMeanBestLengths(tuningResults);

        ParameterSetting selected = null;
        for (var setting : meanBestLengths.keySet()) {
            if (selected == null || isBetterSetting(setting, selected, meanBestLengths)) {
                selected = setting;
            }
        }

        return selected;
    }

    // [setting] -> mean final best length over its seeds
    private static Map<ParameterSetting, Double> getMeanBestLengths(List<ExperimentResult> results) {
        var bestLengths = new LinkedHashMap<ParameterSetting, List<Double>>();
        for (var result : results) {
            var config = result.getConfig();
            var setting = new ParameterSetting(config.getPopulationSize(), config.getMutationProbability());
            bestLengths
                    .computeIfAbsent(setting, key -> new ArrayList<>())
                    .add(result.getSolverResult().getBestSolution().getCost());
        }

        var meanBestLengths = new LinkedHashMap<ParameterSetting, Double>();
        for (var entry : bestLengths.entrySet()) {
            var mean = entry.getValue().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElseThrow();
            meanBestLengths.put(entry.getKey(), mean);
        }

        return meanBestLengths;
    }

    private static boolean isBetterSetting(
            ParameterSetting candidate, ParameterSetting selected, Map<ParameterSetting, Double> meanBestLengths) {
        var candidateMean = meanBestLengths.get(candidate);
        var selectedMean = meanBestLengths.get(selected);
        if (candidateMean < selectedMean - ZERO_TOLERANCE) return true;
        if (candidateMean > selectedMean + ZERO_TOLERANCE) return false;
        if (candidate.getPopulationSize() != selected.getPopulationSize()) {
            return candidate.getPopulationSize() < selected.getPopulationSize();
        }

        return candidate.getMutationProbability() < selected.getMutationProbability();
    }
}
