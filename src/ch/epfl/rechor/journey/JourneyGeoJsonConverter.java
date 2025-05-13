package ch.epfl.rechor.journey;

import ch.epfl.rechor.Json;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the conversion of a journey
 * into a GeoJson document
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class JourneyGeoJsonConverter {
    /**
     * Private constructor for non instantiable
     */
    private JourneyGeoJsonConverter() {
    }

    /**
     * Represents the conversion of a journey into a
     * GeoJSON document representing its path (all stops).
     *
     * @param journey the given journey
     * @return the respective GeoJson document resulted from the journey
     */
    public static String toGeoJson(Journey journey) {
        List<Stop> allStops = new ArrayList<>();
        allStops.add(journey.depStop()); //NU STIU DACA E BINE SI CU ASTA
        //nici eu

        for (Journey.Leg leg : journey.legs()) {
            allStops.add(leg.depStop()); //NU STIU DACA E BINE SI CU ASTA
            for (Journey.Leg.IntermediateStop interStop : leg.intermediateStops()) {
                allStops.add(interStop.stop());
            }
            allStops.add(leg.arrStop()); // NU STIU DACA E BINE SI CU ASTA
        }

        allStops.add(journey.arrStop()); // NU STIU DACA E BINE SI CU ASTA

        List<Json> allCoord = getCoord(allStops);

        Map<Json.JString, Json> map = new HashMap<>();
        map.put(new Json.JString("type"), new Json.JString("LineString"));
        map.put(new Json.JString("coordinates"), new Json.JArray(allCoord));
        Json.JObject jSonMap = new Json.JObject(map);

        return jSonMap.toString();
    }

    /**
     * Returns an array of JSON arrays with both coordinates
     * (longitude and latitude) of the different stops of a journey
     *
     * @param allStops every stop from a journey
     * @return the JSON list of the coordinates of the given stops
     */
    private static List<Json> getCoord(List<Stop> allStops) {
        List<Json> allCoord = new ArrayList<>();
        List<Double> last = null;

        for (Stop stop : allStops) {
            System.out.println(stop.name());
            double power = Math.pow(10, 5);
            double longitude = Math.round(stop.longitude() * power) / power;
            double latitude = Math.round(stop.latitude() * power) / power;
            List<Double> current = List.of(longitude, latitude);

         //   if (last == null || last.equals(current)) {
                allCoord.add(new Json.JArray(List.of(
                        new Json.JNumber(longitude),
                        new Json.JNumber(latitude))));
//                last = current;
//            }
        }

        return allCoord;
    }
}
