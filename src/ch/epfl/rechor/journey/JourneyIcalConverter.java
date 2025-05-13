package ch.epfl.rechor.journey;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.IcalBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * A journey is represented in iCalendar format
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class JourneyIcalConverter {
    /**
     * Returns a string in iCalendar format representing the event
     * that corresponds to the given journey.
     *
     * @param journey the active journey
     * @return a string in iCalendar format representing the event
     * that corresponds to the given journey
     */
    public static String toIcalendar(Journey journey) {
        StringBuilder description = new StringBuilder();
        UUID uid = UUID.randomUUID();
        LocalDateTime currentTime = LocalDateTime.now();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        IcalBuilder builder = new IcalBuilder();
        System.out.println(journey.legs().size());
        for (Journey.Leg leg : journey.legs()) {

            description.append(leg instanceof Journey.Leg.Foot
                    ? FormatterFr.formatLeg(((Journey.Leg.Foot) leg))
                    : FormatterFr.formatLeg(((Journey.Leg.Transport) leg)) );
            description.append("\\n");
        }
        description.deleteCharAt(description.length() - 1);
        description.deleteCharAt(description.length() - 1);

        builder.begin(IcalBuilder.Component.VCALENDAR)
                .add(IcalBuilder.Name.VERSION, "2.0")
                .add(IcalBuilder.Name.PRODID, "ReCHor")
                .begin(IcalBuilder.Component.VEVENT)
                .add(IcalBuilder.Name.UID, uid.toString())
                .add(IcalBuilder.Name.DTSTAMP, currentTime.format(dateTimeFormatter))
                .add(IcalBuilder.Name.DTSTART, journey.depTime())
                .add(IcalBuilder.Name.DTEND, journey.arrTime())
                .add(IcalBuilder.Name.SUMMARY, journey.depStop().name()
                        + " → " + journey.arrStop().name())
                .add(IcalBuilder.Name.DESCRIPTION, description.toString()).end().end();
        return (builder.build());

    }
}
