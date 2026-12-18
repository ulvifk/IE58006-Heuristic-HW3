package heuristic.solvers.geneticalgorithm;

import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/// Tours compared as cycles, through their undirected edge sets with the closing edge included: rotation and
/// reversal do not change a cycle.
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CycleUtils {

    /// The tour's undirected edges as bits: edge {u, v} with u < v -> bit u * cityCount + v. Two tours are the same
    /// cycle exactly when their edge sets are equal.
    ///
    /// e.g. [0, 2, 1] -> edges {0, 2}, {1, 2}, {0, 1} -> bits 2, 5, 1
    public static BitSet getEdgeSet(Tour tour) {
        var cityIds = tour.getCityIds();
        var cityCount = cityIds.size();

        var edgeSet = new BitSet(cityCount * cityCount);
        for (int position = 0; position < cityCount; position++) {
            var cityId = cityIds.get(position);
            var nextCityId = cityIds.get((position + 1) % cityCount);
            edgeSet.set(Math.min(cityId, nextCityId) * cityCount + Math.max(cityId, nextCityId));
        }

        return edgeSet;
    }

    public static int getUniqueCycleCount(List<Solution> solutions) {
        var edgeSets = new HashSet<BitSet>();
        for (var solution : solutions) {
            edgeSets.add(getEdgeSet(solution.getTour()));
        }

        return edgeSets.size();
    }

    /// Mean of D(s, t) = 1 - |E(s) ∩ E(t)| / n over all n-city solution pairs s, t, unordered and duplicates
    /// included: 0 when every solution is the same cycle, 1 when no two share an edge.
    public static double getAverageEdgeDiversity(List<Solution> solutions) {
        var edgeSets = new ArrayList<BitSet>();
        for (var solution : solutions) {
            edgeSets.add(getEdgeSet(solution.getTour()));
        }
        var edgeCount = solutions.getFirst().getTour().getCityIds().size();

        var diversitySum = 0.0;
        for (int first = 0; first < edgeSets.size(); first++) {
            for (int second = first + 1; second < edgeSets.size(); second++) {
                var sharedEdges = (BitSet) edgeSets.get(first).clone();
                sharedEdges.and(edgeSets.get(second));
                diversitySum += 1.0 - (double) sharedEdges.cardinality() / edgeCount;
            }
        }
        var pairCount = edgeSets.size() * (edgeSets.size() - 1) / 2;

        return diversitySum / pairCount;
    }
}
