package heuristic.model.solution;

import heuristic.model.data.DistanceMatrix;
import heuristic.model.data.Tour;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Value;

@Value
public class Solution {

    Tour tour;
    double cost; // closed-tour length, including the return to the first city

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Factory {

        /// Builds the solution of a tour, costed as the sum of the edges between consecutive cities plus the return to
        /// the first city; e.g. [0, 1, 2] -> d(0, 1) + d(1, 2) + d(2, 0).
        public static Solution build(Tour tour, DistanceMatrix distanceMatrix) {
            var cityIds = tour.getCityIds();
            var cost = 0.0;
            for (int position = 0; position < cityIds.size() - 1; position++) {
                cost += distanceMatrix.getDistance(cityIds.get(position), cityIds.get(position + 1));
            }
            cost += distanceMatrix.getDistance(cityIds.getLast(), cityIds.getFirst());

            return new Solution(tour, cost);
        }
    }
}
