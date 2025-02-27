/**
 * The journey is represented in iCalendar format
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor.journey;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.IcalBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.StringJoiner;
import java.util.UUID;


public final class JourneyIcalConverter {
    /**
     * Returns a string in iCalendar format representing the event that corresponds to the given journey.
     *
     * @return a string in iCalendar format representing the event that corresponds to the given journey
     */
    public static String toIcalendar(Journey journey)
    {
        StringBuilder description=new StringBuilder();
        description.append(journey.depStop()).append(" → ").append(journey.arrStop());
        StringJoiner lf = new StringJoiner("\n");
        UUID uid=UUID.randomUUID();
        LocalDateTime currentTime=LocalDateTime.now();
        DateTimeFormatter dateTimeFormatter=DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        IcalBuilder builder = new IcalBuilder();
        for(Journey.Leg leg :journey.legs())
        {
            switch (leg)
            {
                case Journey.Leg.Foot f -> description.append(FormatterFr.formatLeg(f));
                case Journey.Leg.Transport t -> description.append(FormatterFr.formatLeg(t));
            }
            description.append("\n");
        }
        builder.begin(IcalBuilder.Component.VCALENDAR)
                .add(IcalBuilder.Name.VERSION, "2.0")
                .add(IcalBuilder.Name.PRODID, "ReCHor")
                .begin(IcalBuilder.Component.VEVENT)
                .add(IcalBuilder.Name.UID, uid.toString())
                .add(IcalBuilder.Name.DTSTAMP,currentTime.format(dateTimeFormatter))
                .add(IcalBuilder.Name.DTSTART, journey.depTime())
                .add(IcalBuilder.Name.DTEND, journey.arrTime())
                .add(IcalBuilder.Name.SUMMARY, journey.depStop()+" → "+journey.arrStop())
                .add(IcalBuilder.Name.DESCRIPTION,description.toString());


        return builder.build();

    }
}
