package heuristic.solvers.geneticalgorithm;

import static heuristic.Constants.ZERO_TOLERANCE;

import heuristic.model.solution.Solution;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/// The single ranking order of the GA, used for parent selection, survival and reporting.
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RankingUtils {

    /// Returns the solutions in a new list, best first:
    /// - by increasing length; lengths within the tolerance count as equal
    /// - then by the lexicographically smaller city id sequence
    /// - then by input order, since the sort is stable
    ///
    /// e.g. ([0, 2, 1] 10.0, [0, 1, 2] 10.0, [0, 1, 2] 9.0) -> ([0, 1, 2] 9.0, [0, 1, 2] 10.0, [0, 2, 1] 10.0)
    public static List<Solution> rank(List<Solution> solutions) {
        var ranked = new ArrayList<>(solutions);
        ranked.sort(RankingUtils::compare);

        return ranked;
    }

    private static int compare(Solution first, Solution second) {
        if (first.getCost() < second.getCost() - ZERO_TOLERANCE) return -1;
        if (first.getCost() > second.getCost() + ZERO_TOLERANCE) return 1;

        return compareLexicographically(
                first.getTour().getCityIds(), second.getTour().getCityIds());
    }

    private static int compareLexicographically(List<Integer> first, List<Integer> second) {
        for (int position = 0; position < first.size(); position++) {
            var comparison = Integer.compare(first.get(position), second.get(position));
            if (comparison != 0) return comparison;
        }

        return 0;
    }
}
