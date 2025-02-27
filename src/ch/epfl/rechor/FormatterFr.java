/**
 * Formater for displaying text
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;


public final class FormatterFr {
    /**
     * The representation of a duration as text
     *
     * @param duration the duration of a journey or of a stage
     * @return the textual representation of the duration
     */
    public static String formatDuration(Duration duration) {
        if (duration.toMinutes() >= 60) {
            return duration.toHours() + " h " + duration.toMinutesPart() + " min";
        } else {
            return duration.toMinutes() + " min";
        }
    }

    /**
     * The representation of a time as text (hour and minutes)
     *
     * @param dateTime the time
     * @return the textual representation of the time
     */

    public static String formatTime(LocalDateTime dateTime) {
        if (dateTime.getMinute() > 9) {
            DateTimeFormatter fmt = new DateTimeFormatterBuilder().appendValue(ChronoField.HOUR_OF_DAY).appendLiteral("h").appendValue(ChronoField.MINUTE_OF_HOUR).toFormatter();
            return fmt.format(LocalTime.of(dateTime.getHour(), dateTime.getMinute()));

        } else {
            DateTimeFormatter fmt = new DateTimeFormatterBuilder().appendValue(ChronoField.HOUR_OF_DAY).appendLiteral("h0").appendValue(ChronoField.MINUTE_OF_HOUR).toFormatter();
            return fmt.format(LocalTime.of(dateTime.getHour(), dateTime.getMinute()));
        }

    }

    /**
     * The representation of a stop as text (the platform or railway track)
     *
     * @param stop the stop of a stage
     * @return the textual representation of the stop or an empty string if the stop is a station or if its track/platform name is empty.
     */

    public static String formatPlatformName(Stop stop) {
        StringBuilder toFormatPlatform = new StringBuilder();
        if (stop.name() != null && stop.platformName() != null && stop.name() != "" && stop.platformName() != "") {
            String plt = stop.platformName();

            if (Character.isDigit(plt.charAt(0))) {
                toFormatPlatform.append("voie " + stop.platformName());

            } else {
                toFormatPlatform.append("quai " + stop.platformName());
            }
        } else return "";
        return toFormatPlatform.toString();
    }

    /**
     * The representation of a walking stage as text ( transfer or walking journey and the time)
     *
     * @param footLeg the walking stage
     * @return the textual representation of the walking stage.
     */

    public static String formatLeg(Journey.Leg.Foot footLeg) {
        StringBuilder toFormatLeg = new StringBuilder();
        if (footLeg.isTransfer())
            toFormatLeg.append("changement (" + formatDuration(Duration.between(footLeg.depTime(), footLeg.arrTime())));
        else
            toFormatLeg.append("trajet à pied (" + formatDuration(Duration.between(footLeg.depTime(), footLeg.arrTime())));
        toFormatLeg.append(")");
        return toFormatLeg.toString();
    }

    /**
     * The representation of a stage as text (the departure time, the station of departure,
     * the platform (if it exists), the arrival time, the station of arrival,
     * the time of arrival, the platform( if it exists) )
     *
     * @param leg the stage of the journey
     * @return the textual representation of stage.
     */

    public static String formatLeg(Journey.Leg.Transport leg) {
        StringBuilder toFormatLeg = new StringBuilder();
        toFormatLeg.append(formatTime(leg.depTime()));
        toFormatLeg.append(" ");
        toFormatLeg.append(leg.depStop().name());
        if (leg.depStop().platformName() != null) toFormatLeg.append(" (voie " + leg.depStop().platformName() + ")");
        toFormatLeg.append(" → " + leg.arrStop().name() + " (arr. " + formatTime(leg.arrTime()));
        if (leg.arrStop().platformName() != null) {
            toFormatLeg.append(" voie " + leg.arrStop().platformName());

        }
        toFormatLeg.append(")");
        return toFormatLeg.toString();
    }

    /**
     * The representation of a stage's public transportL that travels in a specific direction
     *
     * @param transportLeg the stage's vehicle and direction
     * @return the textual representation of the public transport and the direction that it travels in.
     */

    public static String formatRouteDestination(Journey.Leg.Transport transportLeg) {
        String toFormatRoute = transportLeg.route() + " Direction " + transportLeg.destination();
        return toFormatRoute;
    }
}
