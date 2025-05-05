package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static ch.epfl.rechor.journey.PackedCriteria.payload;

/**
 * This class extracts all optimal journeys corresponding to the
 * given profile and departure station.
 * The journeys are sorted first by the departure time and then
 * by the arrival time.
 * This class is non-instantiable.
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public class JourneyExtractor {

    /**
     * Private constructor to stop instantiation
     */
    private JourneyExtractor() {
    }

    /**
     * Extracts a list of optimal journeys from the given profile and departure station
     *
     * @param profile      the given profile from which the journeys are extracted
     * @param depStationId the departure station for the journeys
     * @return list of optimal journeys that are sorted
     *  first by the departure time and then by the arrival time
     */
    public static List<Journey> journeys(Profile profile, int depStationId) {
        List<Journey> journeys = new ArrayList<>();

        ParetoFront pf = profile.forStation(depStationId);
        int arrStationId = profile.arrStationId();
        TimeTable currentProfile = profile.timeTable();
        Connections connProfile = profile.connections();
        Stations statProfile = currentProfile.stations();
        LocalDate dateProfile = profile.date();
        pf.forEach((long criteria) ->
        {
            List<Journey.Leg> legs = new ArrayList<>();
            int arrMins;
            int depMins = PackedCriteria.depMins(criteria);
            int changes = PackedCriteria.changes(criteria);
            int payload = payload(criteria);

            int linkIdentityConnection = Bits32_24_8.unpack24(payload);
            int noIntermidiateStops;

            if (currentProfile.stationId(connProfile.depStopId(linkIdentityConnection)) != depStationId)
            // there is a walking stage
            {
                String footDepStopName = statProfile.name(depStationId);
                String footDepStopPlatformName = currentProfile.platformName(depStationId);

                Stop footDepStop = createStop(footDepStopName, footDepStopPlatformName, statProfile, depStationId);

                int footArrIndex = currentProfile.stationId(connProfile.depStopId(linkIdentityConnection));
                int footArrivalIndex = connProfile.depStopId(linkIdentityConnection);

                Stop footArrStop = new Stop(statProfile.name(footArrIndex),
                        currentProfile.platformName(connProfile.depStopId(linkIdentityConnection)),
                        statProfile.longitude(footArrIndex),
                        statProfile.latitude(footArrIndex));

                int footArrMins = currentProfile.transfers().minutesBetween
                        (depStationId, currentProfile.stationId(footArrivalIndex));

                legs.add(new Journey.Leg.Foot(footDepStop,
                        dateProfile.atStartOfDay().plusMinutes(depMins),
                        footArrStop,
                        dateProfile.atStartOfDay().plusMinutes(depMins).plusMinutes(footArrMins)));

            }
            long currentCriteria = criteria;
            ParetoFront nextPf;

            Stop arrStop = new Stop(statProfile.name(arrStationId),
                    currentProfile.platformName(arrStationId),
                    statProfile.longitude(arrStationId),
                    statProfile.latitude(arrStationId));

            Stop footArrivalStop;
            int currentConectionId = 0;
            while (changes >= 0) {
                //while there are changes left,
                // each transport leg must be analyzed

                arrMins = PackedCriteria.arrMins(currentCriteria);
                changes = PackedCriteria.changes(currentCriteria);
                payload = payload(currentCriteria);
                noIntermidiateStops = Bits32_24_8.unpack8(payload);
                linkIdentityConnection = Bits32_24_8.unpack24(payload);

                int tripIndex = connProfile.tripId(linkIdentityConnection);
                int routIndex = profile.trips().routeId(tripIndex);
                List<Journey.Leg.IntermediateStop> intermediateStops = new ArrayList<>();
                currentConectionId = linkIdentityConnection;

                // while there are intermediate stops left,
                // each intermediate stop is added to the list
                while (noIntermidiateStops > 0) {

                    int arrIndex = currentProfile.stationId
                            (connProfile.arrStopId(currentConectionId));
                    arrStop = new Stop(statProfile.name(arrIndex), 
                            currentProfile.platformName(connProfile.depStopId(currentConectionId)),
                            statProfile.longitude(arrIndex),
                            statProfile.latitude(arrIndex));
                    int nextConnectionId = connProfile
                            .nextConnectionId(currentConectionId);

                    LocalDateTime stopArrivaltTime = dateProfile.atStartOfDay()
                            .plusMinutes(connProfile.arrMins(currentConectionId));
                    LocalDateTime stopDepartureTime = dateProfile.atStartOfDay()
                            .plusMinutes(connProfile.depMins
                                    (connProfile.nextConnectionId(currentConectionId)));
                    Journey.Leg.IntermediateStop intermediateStop =
                            new Journey.Leg.IntermediateStop(arrStop, 
                                    stopArrivaltTime, 
                                    stopDepartureTime);

                    intermediateStops.add(intermediateStop);

                    currentConectionId = nextConnectionId;
                    noIntermidiateStops--;
                }

                int depStopIndex = connProfile.depStopId(linkIdentityConnection);
                int depStationIndex = currentProfile.stationId(depStopIndex);
                int arrStopIndex = connProfile.arrStopId(currentConectionId);
                int arrStationIndex = currentProfile.stationId(arrStopIndex);

                Stop depStop = new Stop(statProfile.name(
                        currentProfile.stationId(depStopIndex)),
                        currentProfile.platformName(depStopIndex),
                        statProfile.longitude(depStationIndex),
                        statProfile.latitude(depStationIndex));

                arrStop = new Stop(statProfile
                        .name(currentProfile.stationId(arrStopIndex)),
                        currentProfile.platformName(arrStopIndex),
                        statProfile.longitude(arrStationIndex),
                        statProfile.latitude(arrStationIndex));

                //Create the transport leg
                Journey.Leg.Transport transport = new Journey.Leg.Transport(depStop, 
                        dateProfile.atStartOfDay().plusMinutes
                                (connProfile.depMins(linkIdentityConnection)),
                        arrStop,
                        dateProfile.atStartOfDay()
                                .plusMinutes(connProfile.depMins(linkIdentityConnection))
                                .plusMinutes(connProfile.arrMins(currentConectionId)),
                        intermediateStops,
                        currentProfile.routes().vehicle(routIndex),
                        currentProfile.routes().name(routIndex),
                        profile.trips().destination(routIndex));

                legs.add(transport);
                nextPf = profile.forStation(currentProfile.stationId(arrStopIndex));
                changes--;
                if (changes >= 0) {
                    currentCriteria = nextPf.get(arrMins, changes);
                    int nextConnectionId = Bits32_24_8.unpack24(payload(currentCriteria));
                    int footDepartureStopIndex = connProfile.arrStopId(currentConectionId);

                    footArrivalStop = new Stop(statProfile.name(currentProfile.stationId
                            (connProfile.depStopId(nextConnectionId))),
                            currentProfile.platformName(connProfile.depStopId(nextConnectionId)), 
                            statProfile.longitude(currentProfile.stationId
                                            (connProfile.depStopId(nextConnectionId))),
                            statProfile.latitude(currentProfile.stationId
                                    (connProfile.depStopId(nextConnectionId))));

                    // Minutes between the two stations.
                    int minutesBetween = currentProfile.transfers().minutesBetween
                            (currentProfile.stationId(footDepartureStopIndex), currentProfile.stationId(
                                            connProfile.depStopId(nextConnectionId)));

                    legs.add(new Journey.Leg.Foot(arrStop,
                            dateProfile.atStartOfDay().plusMinutes
                                    (connProfile.arrMins(currentConectionId)),
                            footArrivalStop,
                            dateProfile.atStartOfDay().plusMinutes
                                    (connProfile.arrMins(currentConectionId)).plusMinutes(minutesBetween))
                    );
                }
            }
            if (currentProfile.stationId(connProfile.arrStopId(currentConectionId))
                    != profile.arrStationId()) {

                footArrivalStop = new Stop(statProfile.name(profile.arrStationId()),
                        currentProfile.platformName(profile.arrStationId()),
                        statProfile.longitude(profile.arrStationId()),
                        statProfile.latitude(profile.arrStationId()));

                int minutesBetween = currentProfile.transfers().minutesBetween(
                        currentProfile.stationId(connProfile.arrStopId(currentConectionId)),
                        profile.arrStationId());

                legs.add(new Journey.Leg.Foot(arrStop,
                        dateProfile.atStartOfDay().plusMinutes(
                                connProfile.arrMins(connProfile.arrStopId(linkIdentityConnection))),
                        footArrivalStop,
                        dateProfile.atStartOfDay().plusMinutes(connProfile.arrMins
                                (connProfile.arrStopId(linkIdentityConnection)))
                                .plusMinutes(minutesBetween)
                ));
            }
            journeys.add(new Journey(legs));
        });
        //Sort the journeys
        journeys.sort(Comparator
                .comparing(Journey::depTime)
                .thenComparing(Journey::arrTime));
        return journeys;
    }

    private static Stop createStop(String footDepStopName, String footDepStopPlatformName,
                                   Stations statProfile, int depStationId) {
        return new Stop(footDepStopName,
                footDepStopPlatformName,
                statProfile.longitude(depStationId),
                statProfile.latitude(depStationId));
    }
}