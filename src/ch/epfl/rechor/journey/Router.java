package ch.epfl.rechor.journey;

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
        Arrays.fill(minutesForStations, -1);
        int packedInterval = timeTable.transfers().arrivingAt(destinationId);
        int start = PackedRange.startInclusive(packedInterval);
        int end = PackedRange.endExclusive(packedInterval);

        for (int i = start; i < end; i++) {
            int stationId = timeTable.transfers().depStationId(i);
            minutesForStations[stationId] = timeTable.transfers().minutesBetween(stationId, timeTable.stationId(destinationId));
        }

        Profile.Builder profile = new Profile.Builder(timeTable, date, destinationId);
        Connections connections = timeTable.connectionsFor(date);


        for (int i = 0; i < (connections.size()); i++) {

            ParetoFront.Builder frontier = new ParetoFront.Builder();


            ///OPTION 1
            int depStopId = connections.depStopId(i);


            if (minutesForStations[timeTable.transfers().arrivingAt(depStopId)] != -1) {
                frontier.add(connections.arrMins(i) + minutesForStations[depStopId], 0, 0);
            }


            ///OPTION 2
            int thisTripId = connections.tripId(i);

            int nextConnection = connections.nextConnectionId(i);

            if (connections.tripId(thisTripId) == connections.tripId(nextConnection)) {
                frontier.addAll(profile.forTrip(thisTripId));
                if (!frontier.isEmpty()) {
                    profile.setForTrip(i, frontier);
                }
            }

            ///OPTION 3

            if (connections.tripId(depStopId) != connections.tripId(nextConnection) && minutesForStations[depStopId] == -1) {
                int arrStopId = connections.arrStopId(i);
                profile.forStation(arrStopId).forEach((long j) -> {
                    int depMinsTuple = PackedCriteria.depMins(j);
                    int arrMinsConnection = connections.arrMins(arrStopId);
                    if (depMinsTuple >= arrMinsConnection) {
                        frontier.add(arrMinsConnection, PackedCriteria.changes(j) + 1, 0);
                    }
                });
            }

            ///Mise à jour de la frontière de la liaison
            profile.setForTrip(thisTripId, frontier);

            /// Mise à jour des frontières des gares
            int startRange = PackedRange.startInclusive(timeTable.transfers().arrivingAt(depStopId));
            int endRange = PackedRange.endExclusive(timeTable.transfers().arrivingAt(depStopId));
            for (int c = startRange; c < endRange; c++) {
                int sameC=c;
                int duration = connections.depMins(i) - timeTable.transfers().minutes(c);
                frontier.forEach((long tuple) -> {

                    profile.setForStation(connections.depStopId(sameC), new ParetoFront.Builder().add(PackedCriteria.pack(duration,PackedCriteria.arrMins(tuple),PackedCriteria.changes(tuple)
                    )));
                });
            }
        }


        return null;

    }
}
