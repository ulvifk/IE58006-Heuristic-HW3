package heuristic.solvers.geneticalgorithm;

import heuristic.model.data.Tour;
import java.util.ArrayList;
import java.util.Collections;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/// The GA's selection, crossover and mutation operators, given their random draws.
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GeneticOperatorUtils {

    /// Returns the index into a ranked population that roulette-wheel sampling picks for a uniform draw u in [0, 1).
    ///
    /// - rank r (1 = shortest) has weight mu - r + 1, so probability (mu - r + 1) / (mu (mu + 1) / 2)
    /// - the wheel's intervals follow rank order; u picks the first rank whose cumulative probability exceeds it
    ///
    /// e.g. mu = 3: weights 3, 2, 1 of 6 -> u in [0, 1/2) -> 0, [1/2, 5/6) -> 1, [5/6, 1) -> 2
    public static int getRouletteIndex(int populationSize, double u) {
        var totalWeight = populationSize * (populationSize + 1) / 2;
        var pointer = u * totalWeight;

        var cumulativeWeight = 0;
        for (int index = 0; index < populationSize; index++) {
            cumulativeWeight += populationSize - index; // rank index + 1
            if (pointer < cumulativeWeight) return index;
        }

        throw new IllegalArgumentException("roulette draw %f is not below 1".formatted(u));
    }

    /// Order crossover (OX), Chapter 10 convention:
    ///
    /// - the child starts with the first parent's positions segmentStart..segmentEnd, inclusive
    /// - the remaining cities follow in the second parent's order, scanned cyclically from the position after the
    ///   segment's last city
    /// - the child is rotated to start at the first parent's start city, keeping its orientation
    ///
    /// e.g. part A2, segment 4..8: copies [3, 9, 2, 6, 8]; 8 is at position 15 of the second parent, so the scan
    /// starts at 16 -> [3, 9, 2, 6, 8, 18, 19, 12, 0, 11, ...] -> rotated [0, 11, 5, 13, 16, ..., 18, 19, 12]
    public static Tour buildOrderCrossoverChild(Tour firstParent, Tour secondParent, int segmentStart, int segmentEnd) {
        var firstCityIds = firstParent.getCityIds();
        var secondCityIds = secondParent.getCityIds();
        var cityCount = firstCityIds.size();

        var childCityIds = new ArrayList<>(firstCityIds.subList(segmentStart, segmentEnd + 1));
        var isInChild = new boolean[cityCount]; // [cityId] -> the city is already in the child
        for (var cityId : childCityIds) {
            isInChild[cityId] = true;
        }

        var scanStart = secondCityIds.indexOf(firstCityIds.get(segmentEnd)) + 1;
        for (int offset = 0; offset < cityCount; offset++) {
            var cityId = secondCityIds.get((scanStart + offset) % cityCount);
            if (isInChild[cityId]) continue;

            childCityIds.add(cityId);
            isInChild[cityId] = true;
        }

        Collections.rotate(childCityIds, -childCityIds.indexOf(firstCityIds.getFirst()));

        return new Tour(childCityIds);
    }

    /// Swap mutation: a new tour with the cities at the two positions exchanged.
    public static Tour buildSwappedTour(Tour tour, int firstPosition, int secondPosition) {
        var cityIds = new ArrayList<>(tour.getCityIds());
        Collections.swap(cityIds, firstPosition, secondPosition);

        return new Tour(cityIds);
    }
}
