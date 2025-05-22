package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * Represents the profile of all the optimal journeys to get from any station
 * in the network to a given arrival station on a given day
 *
 * @param timeTable the given timetable
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public record Router(TimeTable timeTable) {
    /**
     * Returns the profile of all the optimal trips to get from any station
     * in the network to the destination on the given day
     *
     * @param date          the given date
     * @param destinationId the given destination index
     * @return the profile of all the optimal trips to get from any station
     * in the network to the destination on the given day
     */
    public Profile profile(LocalDate date, int destinationId) {

        int[] minutesForStations = new int[timeTable.stations().size()];
        Arrays.fill(minutesForStations, -1);


        int packedInterval = timeTable.transfers().arrivingAt(destinationId);
        int start = PackedRange.startInclusive(packedInterval);
        int end = PackedRange.endExclusive(packedInterval);
        Connections connections = timeTable.connectionsFor(date);

        Profile.Builder profile = new Profile.Builder(timeTable, date, destinationId);
        for (int i = start; i < end; i++) {
            int stationId = timeTable.transfers().depStationId(i);
            minutesForStations[stationId] = timeTable.transfers()
                    .minutesBetween(stationId, destinationId);

        }
        for (int l = 0; l < (connections.size()); l++) {

            ParetoFront.Builder frontier = new ParetoFront.Builder();
            int thisTripId = connections.tripId(l);
            int arrStopId = connections.arrStopId(l);
            int arrStationId = timeTable.stationId(arrStopId);

            // Option 1: Walk from arrival station to destination
            if (minutesForStations[arrStationId] != -1) {
                long tuple = PackedCriteria.pack(connections.arrMins(l)
                        + minutesForStations[arrStationId], 0, l);
                frontier.add(tuple);
            }

            // Option 2: Continue with the same trip (reuse existing frontier)
            ParetoFront.Builder existingFrontier = profile.forTrip(thisTripId);
            if (existingFrontier == null) {
                profile.setForTrip(thisTripId, new ParetoFront.Builder());
            } else {
                frontier.addAll(profile.forTrip(thisTripId));
            }

            // Option 3: Change vehicle at the end of this connection
            if (profile.forStation(arrStationId) == null) {
                profile.setForStation(arrStationId, new ParetoFront.Builder());
            }
            ParetoFront.Builder stationFrontier = profile.forStation(arrStationId);
            int arrMinsConnection = connections.arrMins(l);

            int finalI1 = l;
            stationFrontier.forEach((long tuple) -> {
                int depMinsTuple = PackedCriteria.depMins(tuple);
                if (depMinsTuple >= arrMinsConnection) {
                    long newTuple = PackedCriteria.pack(PackedCriteria.arrMins(tuple),
                            PackedCriteria.changes(tuple) + 1, finalI1);
                    frontier.add(newTuple);
                }
            });

            if (frontier.isEmpty()) continue;

            int depStatId = timeTable.stationId(connections.depStopId(l));
            ParetoFront.Builder depStatFront = profile.forStation(depStatId);
            if (profile.forStation((timeTable.stationId
                    (connections.depStopId(l)))) != null &&
                    depStatFront.fullyDominates(frontier, connections.depMins(l))) {
                continue;
            }

            // Update trip frontier
            profile.forTrip(thisTripId).addAll(frontier);

            // Update station frontiers

            if (allAreDominated(frontier, profile.forStation(timeTable.stationId(connections.depStopId(l))),connections.depMins(l))) continue;
            int packedRange = timeTable.transfers().arrivingAt(
                    timeTable.stationId(connections.depStopId(l)));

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
                    int noIntStops = connections.tripPos(PackedCriteria.payload(tuple))
                            - connections.tripPos(finalI2);
                    newTuple = PackedCriteria.withDepMins(PackedCriteria.withPayload
                            (tuple, Bits32_24_8.pack(finalI2, noIntStops)), d);


                    newTuple = PackedCriteria.withPayload(newTuple,
                            Bits32_24_8.pack(finalI2, noIntStops));
                    depFrontier.add(newTuple);
                });
                profile.forStation(fromStationId).addAll(depFrontier);
            }
        }
        return profile.build();
    }

    /**
     * Checks if all the elements in the given ParetoFront `f` are dominated by at least
     * one element in another ParetoFront `p` when adjusted to a common departure time.
     *
     * @param f the ParetoFront whose elements we want to check for domination
     * @param p the ParetoFront used as the reference set for domination
     * @param dep he departure time used to normalize tuples from `f`
     * @return true if every tuple in `f` is dominated (or equal) to at least one tuple
     * in `p`, false otherwise
     */
    private boolean allAreDominated(ParetoFront.Builder f, ParetoFront.Builder p, int dep) {
        if (f == null || f.isEmpty()) return true;
        if (p == null || p.isEmpty()) return false;

        final boolean[] allDominated = {true};

        f.forEach(c -> {
            final boolean[] dominated = {false};
            p.forEach(t -> {
                if (PackedCriteria.dominatesOrIsEqual(t, PackedCriteria.withDepMins(c,dep))) {
                    dominated[0] = true;
                }
            });
            if (!dominated[0]) {
                allDominated[0] = false;
            }
        });

        return allDominated[0];
    }

}
