package heuristic.solvers.geneticalgorithm;

import heuristic.model.solution.Solution;
import java.util.List;

/// (mu + lambda) survival: the best populationSize solutions of the pool, duplicates included.
class ElitistSurvivorSelection implements SurvivorSelection {

    @Override
    public List<Solution> selectSurvivors(List<Solution> rankedPool, int populationSize) {
        return List.copyOf(rankedPool.subList(0, populationSize));
    }
}
