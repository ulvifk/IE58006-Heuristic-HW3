package heuristic.localsearch;

import static heuristic.Constants.ZERO_TOLERANCE;

import java.util.Optional;

/// Scans the whole neighbourhood and keeps the feasible move with the highest gain, among moves that improve by more
/// than the tolerance.
///
/// - a later move replaces the best only when its gain is higher by more than the tolerance, so among equal gains
///   the first in the generator's order wins
public class BestMoveConsumer<M extends Move> implements MoveConsumer<M> {

    private M bestMove; // null until an improving move arrives

    @Override
    public boolean accept(M move) {
        if (!move.isFeasible()) return true;
        if (!isBetterThanBestMove(move)) return true;

        bestMove = move;

        return true;
    }

    /// Empty when no feasible move improves the solution.
    public Optional<M> getBestMove() {
        return Optional.ofNullable(bestMove);
    }

    private boolean isBetterThanBestMove(M move) {
        if (move.getGain() <= ZERO_TOLERANCE) return false;
        if (bestMove == null) return true;

        return move.getGain() > bestMove.getGain() + ZERO_TOLERANCE;
    }
}
