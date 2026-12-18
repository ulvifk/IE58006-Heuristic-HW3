package heuristic.localsearch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import heuristic.model.data.ProblemData;
import heuristic.model.data.ProblemDataParser;
import heuristic.model.solution.Solution;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TwoOptMoveGeneratorTest {

    private ProblemData problemData;
    private Solution baselineSolution;

    @BeforeEach
    void loadBaseline() throws IOException {
        problemData = ProblemDataParser.fromJson(Files.readString(Path.of("instances/tsp20.json")));
        baselineSolution = Solution.Factory.build(problemData.getInitialTour(), problemData.getDistanceMatrix());
    }

    // sum over i = 0..17 of (18 - i) pairs with j >= i + 2; all but the full-tour reversal (0, 19) are valid
    @Test
    void forEachMoveHandsOver171MovesOfWhich170AreFeasible() {
        var moves = new ArrayList<TwoOptMove>();

        new TwoOptMoveGenerator(problemData.getDistanceMatrix()).forEachMove(baselineSolution, moves::add);

        assertEquals(171, moves.size());
        assertEquals(170, moves.stream().filter(TwoOptMove::isFeasible).count());
    }

    // the order decides ties in the memetic 2-opt step: the smallest (i, j) comes first
    @Test
    void forEachMoveOrdersByIThenJ() {
        var tours = new ArrayList<List<Integer>>();

        new TwoOptMoveGenerator(problemData.getDistanceMatrix()).forEachMove(baselineSolution, move -> {
            tours.add(move.apply().getTour().getCityIds());
            return true;
        });

        assertEquals(getReversed(1, 2), tours.get(0));
        assertEquals(getReversed(1, 19), tours.get(17));
        assertEquals(getReversed(2, 3), tours.get(18));
        assertEquals(getReversed(18, 19), tours.getLast());
    }

    @Test
    void forEachMoveStopsWhenTheConsumerSaysSo() {
        var handedOverCount = new int[] {0};

        new TwoOptMoveGenerator(problemData.getDistanceMatrix()).forEachMove(baselineSolution, move -> {
            handedOverCount[0]++;
            return handedOverCount[0] < 3;
        });

        assertEquals(3, handedOverCount[0]);
    }

    // the baseline tour with positions first..last reversed, as move (first - 1, last) does
    private List<Integer> getReversed(int first, int last) {
        var cityIds = new ArrayList<>(baselineSolution.getTour().getCityIds());
        Collections.reverse(cityIds.subList(first, last + 1));

        return cityIds;
    }
}
