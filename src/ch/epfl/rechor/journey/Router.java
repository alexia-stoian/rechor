package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;

import java.time.LocalDate;
import java.util.Arrays;

///de verificat exceptie timetable null
public record Router(TimeTable timeTable) {
    private static int[] minutesForStations;

    public Router {
    }

    public Profile profile(LocalDate date, int destinationId) {
        minutesForStations = new int[timeTable.stations().size()];
        Arrays.fill(minutesForStations, -1);

        int packedInterval = timeTable.transfers().arrivingAt(destinationId);
        int start = PackedRange.startInclusive(packedInterval);
        int end = PackedRange.endExclusive(packedInterval);
        Connections connections = timeTable.connectionsFor(date);

        Profile.Builder profile = new Profile.Builder(timeTable, date, destinationId);
        for (int i = start; i < end; i++) {
            int stationId = timeTable.transfers().depStationId(i);
            minutesForStations[stationId] = timeTable.transfers().minutesBetween(stationId, destinationId);

        }
/// liason = connection
        for (int l = 0; l < (connections.size()); l++) {

            ParetoFront.Builder frontier = new ParetoFront.Builder();

            int thisTripId = connections.tripId(l);
            int arrStopId = connections.arrStopId(l);
            int arrStationId = timeTable.stationId(arrStopId);

            ///OPTION 1

            if (minutesForStations[arrStationId] != -1) {
                long tuple = PackedCriteria.pack(connections.arrMins(l) + minutesForStations[arrStationId], 0, l);
                frontier.add(tuple);
            }

            ///OPTION 2
            ParetoFront.Builder existingFrontier = profile.forTrip(thisTripId);
            if (existingFrontier == null) {
                profile.setForTrip(thisTripId, new ParetoFront.Builder());
            } else {
                frontier.addAll(profile.forTrip(thisTripId));
            }


            ///OPTION 3
            if (profile.forStation(arrStationId) == null) {
                profile.setForStation(arrStationId, new ParetoFront.Builder());
            }
            ParetoFront.Builder stationFrontier = profile.forStation(arrStationId);
            int arrMinsConnection = connections.arrMins(l);

            int finalI1 = l;
            stationFrontier.forEach((long tuple) -> {
                int depMinsTuple = PackedCriteria.depMins(tuple);
                if (depMinsTuple >= arrMinsConnection) {
                    long newTuple = PackedCriteria.pack(PackedCriteria.arrMins(tuple), PackedCriteria.changes(tuple) + 1, finalI1);
                    frontier.add(newTuple);
                }
            });

            ///Mise à jour de la frontière de la liaison

            //   ajouter à p[trp(l)] tous les tuples de f
            if (profile.forTrip(thisTripId) == null) {
                profile.setForTrip(thisTripId, new ParetoFront.Builder());
            }
            profile.forTrip(thisTripId).addAll(frontier);
            /// Mise à jour des frontières des gares


            int packedRange = timeTable.transfers().arrivingAt(timeTable.stationId(connections.depStopId(l)));

            int startRange = PackedRange.startInclusive(packedRange);
            int endRange = PackedRange.endExclusive(packedRange);
            for (int c = startRange; c < endRange; c++) {//c e transfer
                int fromStationId = timeTable.transfers().depStationId(c);
                int duration = timeTable.transfers().minutes(c);
                int d = connections.depMins(l) - duration;

                if (profile.forStation(fromStationId) == null) {
                    profile.setForStation(fromStationId, new ParetoFront.Builder());
                }
                int finalI2 = l;
                ParetoFront.Builder depFrontier = new ParetoFront.Builder();
                frontier.forEach((long tuple) -> {
                    long newTuple;
                    int noIntStops = connections.tripPos(PackedCriteria.payload(tuple)) -
                            connections.tripPos(finalI2);
                    newTuple = PackedCriteria.withDepMins(PackedCriteria.withPayload(tuple,Bits32_24_8.pack(finalI2,
                            noIntStops)), d);
                    newTuple = PackedCriteria.withPayload(newTuple, Bits32_24_8.pack(finalI2,
                            noIntStops));
                    depFrontier.add(newTuple);
                    profile.forStation(fromStationId).add(newTuple);
                });
                profile.forStation(fromStationId).addAll(depFrontier);
            }
        }
        return profile.build();
    }
}
