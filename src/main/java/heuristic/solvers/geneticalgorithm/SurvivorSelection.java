package heuristic.solvers.geneticalgorithm;

import heuristic.model.solution.Solution;
import java.util.List;

/// Chooses the next population from the pool of parents and children, without evaluating anything.
interface SurvivorSelection {

    /// Takes the pool ranked by RankingUtils, parents before children in input order, and returns populationSize
    /// survivors, ranked the same way.
    List<Solution> selectSurvivors(List<Solution> rankedPool, int populationSize);
}
