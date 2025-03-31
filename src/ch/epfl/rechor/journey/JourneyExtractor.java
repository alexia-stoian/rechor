package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;

import javax.sound.midi.Soundbank;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class JourneyExtractor {
        private JourneyExtractor() {
    }

    public static List<Journey> journeys(Profile profile, int depStationId) {
        List<Journey> journeys = new ArrayList<Journey>();

        ParetoFront pf = profile.forStation(depStationId);
        int arrStationId = profile.arrStationId();

        pf.forEach((long criteria) ->
        {
            List<Journey.Leg> legs = new ArrayList<Journey.Leg>();
            int arrMins = PackedCriteria.arrMins(criteria);
            int depMins = PackedCriteria.depMins(criteria);
            int changes = PackedCriteria.changes(criteria);
            int payload = PackedCriteria.payload(criteria);
            int linkIdentity = Bits32_24_8.unpack24(payload);
            if(profile.timeTable().stationId(profile.connections().depStopId(linkIdentity))!=depStationId)  // trb sa mearga pe jos
            {
                Stop footstopdep=new Stop(profile.timeTable().stations().name(depStationId),
                        profile.timeTable().platformName(depStationId),
                        profile.timeTable().stations().longitude(depStationId),
                        profile.timeTable().stations().latitude(depStationId));
                LocalDateTime footdeptime=profile.date().atStartOfDay().plusMinutes(PackedCriteria.depMins(criteria));

                Stop footstoparr=new Stop(profile.timeTable().stations().name(profile.connections().depStopId(depStationId)),
                        profile.timeTable().platformName(profile.connections().depStopId(depStationId)),
                        profile.timeTable().stations().longitude(profile.connections().depStopId(depStationId)),
                        profile.timeTable().stations().latitude(profile.connections().depStopId(depStationId)));
                int arrIndex=profile.connections().depStopId(linkIdentity);

                LocalDateTime footarrtime=footdeptime.plusMinutes(profile.timeTable().
                        transfers().minutesBetween(depStationId,profile.timeTable().stationId(profile.connections().depStopId(linkIdentity)))) ;

                legs.add(new Journey.Leg.Foot(footstopdep,footdeptime,footstoparr,footarrtime));
            }
            List<Journey.Leg>auxLeg=new ArrayList<>();

            int trIndex=profile.timeTable().connectionsFor(profile.date()).tripId(linkIdentity);
            int rtIndex=profile.trips().routeId(trIndex);


            String routeName=profile.timeTable().routes().name(rtIndex);
            Vehicle vehicleType=profile.timeTable().routes().vehicle(rtIndex);
            String dest=profile.timeTable().tripsFor(profile.date()).destination(trIndex);


            int noIntStop = Bits32_24_8.unpack8(payload);
            while (changes >= 0) {
                int stopId = profile.connections().depStopId(linkIdentity);
                String name = profile.timeTable().stations().name(profile.timeTable().stationId(stopId));
               // System.out.println(profile.timeTable().stationId(stopId));
              //  System.out.println(name);
                //String platformName = profile.timeTable().platforms().name(profile.timeTable().stationId(stopId));
                String platformName=new String();

                 if(!profile.timeTable().isStationId(profile.timeTable().stationId(stopId))) {
                      platformName = profile.timeTable().platforms().name(profile.timeTable().stationId(stopId));
                 }
                //  profile.timeTable().platformName(linkIdentity);
                Stop depStop = new Stop(name, platformName, profile.timeTable().stations().longitude(profile.timeTable().stationId(stopId)),
                        profile.timeTable().stations().latitude(profile.timeTable().stationId(stopId)));
//                Journey.Leg.IntermediateStop depIntStop = new Journey.Leg.IntermediateStop(depStop,
//                        profile.date().atStartOfDay().plusMinutes(arrMins),
//                        profile.date().atStartOfDay().plusMinutes(depMins));
                int arrId = profile.connections().arrStopId(linkIdentity);
                String platformName1 = profile.timeTable().platformName(profile.timeTable().stationId(arrId));
                String name1 = profile.timeTable().stations().name(profile.timeTable().stationId(arrId));
                Stop arrStop = new Stop(name1, platformName1, profile.timeTable().stations().longitude(profile.timeTable().stationId(arrId)),
                        profile.timeTable().stations().latitude(profile.timeTable().stationId(arrId)));
//
//                Journey.Leg.IntermediateStop arrIntStop = new Journey.Leg.IntermediateStop(arrStop,
//                        profile.date().atStartOfDay().plusMinutes(arrMins)
//                        , profile.date().atStartOfDay().plusMinutes(depMins));
                changes--;
                List<Journey.Leg.IntermediateStop> intermediateStops = new ArrayList<>();
                while (noIntStop >= 0) {

                    stopId = profile.connections().nextConnectionId(profile.timeTable().stationId(stopId));

                    platformName = profile.timeTable().platformName(profile.timeTable().stationId(stopId));
                    name = profile.timeTable().stations().name(profile.timeTable().stationId(stopId));
                    Stop theStop = new Stop(name, platformName, profile.timeTable().stations().longitude(profile.timeTable().stationId(stopId)),
                            profile.timeTable().stations().latitude(profile.timeTable().stationId(stopId)));
                    System.out.println("intra the stop");


                            //profile.date().atStartOfDay().plusMinutes(profile.connections().arrMins(profile.timeTable().stationId(stopId))),
                            //profile.date().atStartOfDay().plusMinutes(profile.connections().depMins(profile.timeTable().stationId(stopId))));
                    System.out.println("intra nextstop");

//                    Journey.Leg.IntermediateStop nextStop =    new Journey.Leg.IntermediateStop(
//                                    theStop,
//                            profile.date().atStartOfDay().plusMinutes(profile.connections().arrMins(profile.timeTable().stationId(stopId))),
//                            profile.date().atStartOfDay().plusMinutes(profile.connections().depMins(profile.timeTable().stationId(stopId))));
//

                    System.out.println("merge okpok");
                   noIntStop--;
                }

                Journey.Leg.Transport t = new Journey.Leg.Transport(depStop,
                        profile.date().atStartOfDay().plusMinutes(depMins%60).plusHours(depMins/60), arrStop,
                        profile.date().atStartOfDay().plusMinutes(arrMins%60).plusHours(arrMins/60), intermediateStops,
                        profile.timeTable().routes().vehicle(linkIdentity),
                        profile.timeTable().routes().name(linkIdentity),
                        profile.timeTable().stations().name(arrStationId));
                System.out.println("merge dupa nextstop");

                legs.add(t);
                journeys.add(new Journey(legs));
            }
        });
        return journeys;
    }
}
