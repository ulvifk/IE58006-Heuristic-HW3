package heuristic.localsearch;

import heuristic.model.solution.Solution;
import lombok.RequiredArgsConstructor;

/// One best-improvement step over a neighbourhood: scans every move and applies the one with the highest gain.
@RequiredArgsConstructor
public class BestImprovementNeighborhood<M extends Move> {

    private final MoveGenerator<M> moveGenerator;

    /// Returns the improved solution, or the very same solution object when no move improves it, so the caller
    /// detects "no improvement" by identity.
    public Solution improve(Solution solution) {
        var consumer = new BestMoveConsumer<M>();
        moveGenerator.forEachMove(solution, consumer);

        var bestMove = consumer.getBestMove();
        if (bestMove.isEmpty()) return solution;

        return bestMove.get().apply();
    }
}
