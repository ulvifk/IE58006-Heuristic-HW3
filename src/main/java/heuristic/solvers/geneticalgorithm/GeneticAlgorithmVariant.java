package heuristic.solvers.geneticalgorithm;

public enum GeneticAlgorithmVariant {
    PLAIN, // elitist (mu + lambda) survival
    DIVERSITY_CONTROLLED, // survival keeps one solution per distinct cycle while it can
    MEMETIC // plain, plus one best-improvement 2-opt step on every fifth child
}
