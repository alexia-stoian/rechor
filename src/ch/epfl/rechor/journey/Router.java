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
            int arrStopId=connections.arrStopId(i);
            int arrStationId=timeTable.stationId(arrStopId);

            if (minutesForStations[arrStationId] != -1) {
                long tuple=PackedCriteria.pack(connections.arrMins(i) + minutesForStations[arrStationId],0,connections.nextConnectionId(i));
                System.out.println("intra op1");
           //     tuple=PackedCriteria.withDepMins(tuple,connections.depMins(i));
                frontier.add(tuple);
            }

            ///OPTION 2
         //   if (timeTable.tripsFor(date).routeId(thisTripId) == timeTable.tripsFor(date).routeId(connections.tripId(nextConnection))) {
                if (profile.forTrip(thisTripId) == null) {
                    profile.setForTrip(thisTripId, new ParetoFront.Builder());
                }
             //   System.out.println("intra op2");
                frontier.addAll(profile.forTrip(thisTripId));
                //profile.setForTrip(thisTripId, frontier);
       //     }

            ///OPTION 3
            int packedRange=timeTable.transfers().arrivingAt(timeTable.stationId(connections.arrStopId(i)));

            int startRange = PackedRange.startInclusive(packedRange);
            int endRange = PackedRange.endExclusive(packedRange);
            //for (int c=startRange;c<endRange;c++)
            {// transferuri
//// Option 3: changer de véhicule à la fin de l
//14:   pour tous les tuples t de p[arr(l)]:
//15:     si h_dep(t) >= h_arr(l):
//16:       ajouter à f le tuple (h_arr(t), chg(t) + 1)
                 arrStationId = timeTable.stationId(connections.arrStopId(i));
                int finalI = i;
                if (profile.forStation(arrStationId) == null) {
                    profile.setForStation(arrStationId, new ParetoFront.Builder());
                }
                //if (timeTable.transfers() >= PackedCriteria.arrMins(c))
                profile.forStation(arrStationId).forEach((long j) -> {
                    int depMinsTuple = PackedCriteria.depMins(j);
                    int arrMinsConnection = connections.arrMins(finalI);
                    if (depMinsTuple >= arrMinsConnection) {
                        long tuple=PackedCriteria.pack(arrMinsConnection,PackedCriteria.changes(j)+1,finalI);
               //         tuple=PackedCriteria.withDepMins(tuple,depMinsTuple);
                        frontier.add(tuple);
                    }
                });
            }
            ///Mise à jour de la frontière de la liaison

            //   ajouter à p[trp(l)] tous les tuples de f
            if (profile.forTrip(thisTripId) == null) {
                profile.setForStation(thisTripId, new ParetoFront.Builder());
            }
            frontier.addAll(profile.forTrip(thisTripId));
            profile.setForTrip(thisTripId, frontier);

            /// Mise à jour des frontières des gares

//            pour tous les changements c arrivant à dep(l):
//            23:     d = h_dep(l) - dur(c)
//            24:     pour tous les tuples t de f:
//            25:       ajouter à p[dep(c)] le tuple (d, h_arr(t), chg(t))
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
                ParetoFront.Builder newFrontier=new ParetoFront.Builder();

                frontier.forEach((long tuple) -> {
                    //(d, h_arr(t), chg(t))
                       long newTuple=PackedCriteria.pack(PackedCriteria.arrMins(tuple),PackedCriteria.changes(tuple),0);
                        newTuple=PackedCriteria.withDepMins(newTuple,duration);
                        newFrontier.add(newTuple);
                       // profile.setForStation(timeTable.transfers().depStationId(sameC),frontier.add(newTuple));
                     //   profile.forStation(timeTable.transfers().depStationId(sameC)).add(newTuple);
                    });
                profile.setForStation(timeTable.transfers().depStationId(sameC),newFrontier);

            }
        }
        return profile.build();
    }
}
