package ch.epfl.rechor.journey;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class JourneyExtractor {
    private JourneyExtractor() {
    }

    public static List<Journey> journeys(Profile profile, int depStationId) {
        List<Journey> journeys = new ArrayList<Journey>();
        ParetoFront pf = profile.forStation(depStationId);
        int arrStationId = profile.arrStationId();
        pf.forEach((long criteria) -> {
            List<Journey.Leg> legs = new ArrayList<Journey.Leg>();

        });
      //  journeys.sort(Comparator).comparing(Journey::depTime).thenComparing(Journey::arrTime);
return  null;
    }

}
