package ch.epfl.rechor.journey;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Locale;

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
        for (int i = 0; i < (connections.size()); i++) {
            ParetoFront.Builder frontier = new ParetoFront.Builder();

            int thisTripId = connections.tripId(i);

            int nextConnection = connections.nextConnectionId(i);
            ///OPTION 1
        /// walk from the arrival of i to the destination
            ///7:   if there exists a transfer c from arr(i) to dst:
            // //8:     add to f the tuple (h_arr(l) + dur(c), 0)
            int arrStopId=connections.depStopId(i);
            int arrStationId=timeTable.stationId(arrStopId);

            if (minutesForStations[arrStationId] != -1) {
                long tuple=PackedCriteria.pack(connections.arrMins(i) + minutesForStations[arrStationId],0,connections.nextConnectionId(i));

           //     tuple=PackedCriteria.withDepMins(tuple,connections.depMins(i));
                frontier.add(tuple);
            }

            ///OPTION 2
            if (timeTable.tripsFor(date).routeId(thisTripId) == timeTable.tripsFor(date).routeId(connections.tripId(nextConnection))) {
                if (profile.forTrip(thisTripId) == null) {
                    profile.setForTrip(thisTripId, new ParetoFront.Builder());
                }
                frontier.addAll(profile.forTrip(thisTripId));
                profile.setForTrip(thisTripId, frontier);
            }

            ///OPTION 3
            int packedRange=timeTable.transfers().arrivingAt(timeTable.stationId(connections.arrStopId(i)));

            int startRange = PackedRange.startInclusive(packedRange);
            int endRange = PackedRange.endExclusive(packedRange);
            for (int c=startRange;c<endRange;c++)
            {// transferuri

                 arrStationId = timeTable.stationId(connections.arrStopId(i));
                int finalI = i;
                if (profile.forStation(arrStationId) == null) {
                    profile.setForStation(arrStationId, new ParetoFront.Builder());
                }
                profile.forStation(arrStationId).forEach((long j) -> {
                    int depMinsTuple = PackedCriteria.depMins(j);
                    int arrMinsConnection = connections.arrMins(finalI);
                    if (depMinsTuple >= arrMinsConnection) {
                        long tuple=PackedCriteria.pack(arrMinsConnection,PackedCriteria.changes(j)+1,finalI);
                    //    tuple=PackedCriteria.withDepMins(tuple,depMinsTuple);
                        frontier.add(tuple);
                    }
                });
            }
            ///Mise à jour de la frontière de la liaison
            profile.setForTrip(thisTripId, frontier);

            /// Mise à jour des frontières des gares
            packedRange=timeTable.transfers().arrivingAt(timeTable.stationId(connections.depStopId(i)));

            startRange = PackedRange.startInclusive(packedRange);
            endRange = PackedRange.endExclusive(packedRange);
            for (int c = startRange; c < endRange; c++) {//c e transfer
                int sameC = c;
                int duration = connections.depMins(i) - timeTable.transfers().minutes(sameC);
                if (profile.forStation(timeTable.transfers().depStationId(sameC)) == null) {
                    profile.setForStation(timeTable.transfers().depStationId(sameC), new ParetoFront.Builder());
                }
                int finalI1 = i;
                frontier.forEach((long tuple) -> {
                       long newTuple=PackedCriteria.pack(PackedCriteria.arrMins(tuple),PackedCriteria.changes(tuple),0);
                        newTuple=PackedCriteria.withDepMins(newTuple,duration);
                        profile.forStation(timeTable.transfers().depStationId(sameC)).add(newTuple);
                    });

            }
        }
        return profile.build();
    }
}
