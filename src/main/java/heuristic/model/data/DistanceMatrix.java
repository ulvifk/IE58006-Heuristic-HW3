package heuristic.model.data;

import java.util.List;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@EqualsAndHashCode
public class DistanceMatrix {

    @Getter
    private final double[][] distances; // [fromCityId][toCityId] -> Euclidean distance rounded to two decimals

    public double getDistance(int fromCityId, int toCityId) {
        return distances[fromCityId][toCityId];
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Factory {

        /// Builds the distances between every pair of cities, each rounded to two decimals before any tour sums them,
        /// as the assignment defines them; e.g. (0.5, 0.5) to (2.0, 0.8) -> sqrt(2.34) = 1.5297 -> 1.53.
        public static DistanceMatrix build(List<City> cities) {
            var distances = new double[cities.size()][cities.size()];
            for (var from : cities) {
                for (var to : cities) {
                    distances[from.getId()][to.getId()] = getRoundedDistance(from, to);
                }
            }

            return new DistanceMatrix(distances);
        }

        private static double getRoundedDistance(City from, City to) {
            var distance = Math.hypot(from.getX() - to.getX(), from.getY() - to.getY());
            return Math.round(distance * 100) / 100.0;
        }
    }
}
