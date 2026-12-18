package heuristic.solvers.geneticalgorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import heuristic.model.data.Tour;
import heuristic.model.solution.Solution;
import java.util.List;
import org.junit.jupiter.api.Test;

class RankingUtilsTest {

    @Test
    void rankOrdersByLengthThenByCityIds() {
        var longerSecond = new Solution(new Tour(List.of(0, 2, 1)), 10.0);
        var longerFirst = new Solution(new Tour(List.of(0, 1, 2)), 10.0);
        var shortest = new Solution(new Tour(List.of(0, 1, 2)), 9.0);

        var ranked = RankingUtils.rank(List.of(longerSecond, longerFirst, shortest));

        assertEquals(List.of(shortest, longerFirst, longerSecond), ranked);
    }

    @Test
    void rankTreatsLengthsWithinTheToleranceAsEqual() {
        var first = new Solution(new Tour(List.of(0, 2, 1)), 10.0);
        var second = new Solution(new Tour(List.of(0, 1, 2)), 10.0 + 1e-9);

        assertEquals(List.of(second, first), RankingUtils.rank(List.of(first, second)));
    }

    @Test
    void rankKeepsTheInputOrderOfIdenticalSolutions() {
        var first = new Solution(new Tour(List.of(0, 1, 2)), 10.0);
        var second = new Solution(new Tour(List.of(0, 1, 2)), 10.0);

        var ranked = RankingUtils.rank(List.of(first, second));

        assertSame(first, ranked.getFirst());
        assertSame(second, ranked.getLast());
    }
}
