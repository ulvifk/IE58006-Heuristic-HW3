package heuristic.model.data;

import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Value;

@Value
public class ProblemData {

    List<City> cities; // [cityId] -> city
    Tour initialTour; // the baseline tour, the first member of every initial population
    DistanceMatrix distanceMatrix;

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Factory {

        public static ProblemData build(List<City> cities, Tour initialTour) {
            return new ProblemData(cities, initialTour, DistanceMatrix.Factory.build(cities));
        }
    }
}
