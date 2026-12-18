package heuristic.solvers.geneticalgorithm;

import heuristic.model.solution.Solution;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;

/// Diversity-controlled survival: keeps the best solution of each distinct cycle, best cycles first, until
/// populationSize survivors are chosen. When the pool has fewer distinct cycles, the best of the remaining
/// duplicates fill the free places.
///
/// e.g. pool A1, A2, B, C (A2 the same cycle as A1), populationSize 3 -> A1, B, C; populationSize 4 -> A1, A2, B, C
class DistinctCycleSurvivorSelection implements SurvivorSelection {

    @Override
    public List<Solution> selectSurvivors(List<Solution> rankedPool, int populationSize) {
        var seenEdgeSets = new HashSet<BitSet>();
        var bestOfEachCycle = new ArrayList<Solution>();
        var duplicates = new ArrayList<Solution>();
        for (var solution : rankedPool) {
            if (seenEdgeSets.add(CycleUtils.getEdgeSet(solution.getTour()))) {
                bestOfEachCycle.add(solution);
            } else {
                duplicates.add(solution);
            }
        }

        var survivors = new ArrayList<>(bestOfEachCycle.subList(0, Math.min(populationSize, bestOfEachCycle.size())));
        survivors.addAll(duplicates.subList(0, populationSize - survivors.size()));

        return RankingUtils.rank(survivors);
    }
}
