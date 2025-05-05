package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

/**
 * Formatter for displaying text
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class FormatterFr {
    private static final DateTimeFormatter fmt = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.HOUR_OF_DAY)
            .appendLiteral("h")
            .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
            .toFormatter();
    /**
     * Private constructor for non instantiable
     */
    private FormatterFr() {}
    /**
     * The representation of a duration as text.
     *
     * @param duration the duration of a journey or of a stage
     * @return the textual representation of the duration
     */
    public static String formatDuration(Duration duration) {
        return duration.toMinutes() >= 60
                ? duration.toHours() + " h " + duration.toMinutesPart() + " min"
                : duration.toMinutes() + " min";
    }

    /**
     * The representation of a time as text (hour and minutes).
     *
     * @param dateTime the time
     * @return the textual representation of the time
     */

    public static String formatTime(LocalDateTime dateTime) {
        return fmt.format(LocalTime.of(dateTime.getHour(), dateTime.getMinute()));
    }

    /**
     * Returns the textual representation of the track or platform of the
     * given stop or an empty string if the stop in question is a station,
     * or if its track/platform name is empty.
     *
     * @param stop the stop of a stage
     * @return the textual representation of the track or platform of the
     * given stop or an empty string if the stop in question is a station,
     * or if its track/platform name is empty
     */

    public static String formatPlatformName(Stop stop) {
        if (stop.name() == null
                || stop.platformName() == null
                || stop.name().isEmpty()
                || stop.platformName().isEmpty()){
            return "";
        }
        return (Character.isDigit(stop.platformName().charAt(0)) ? "voie ": "quai ")
                + (stop.platformName());
    }

    /**
     * The representation of a walking stage as text ( transfer or walking
     * journey and the time).
     *
     * @param footLeg the walking stage
     * @return the textual representation of the walking stage.
     */

    public static String formatLeg(Journey.Leg.Foot footLeg) {
        return (footLeg.isTransfer() ? "changement (" : "trajet à pied (")
                + formatDuration(Duration.between(footLeg.depTime(), footLeg.arrTime()))
                + ")";
    }

    /**
     * The representation of a stage as text (the departure time, the station
     * of departure, the platform (if it exists), the arrival time, the
     * station of arrival, the time of arrival, the platform (if it exists)).
     *
     * @param leg the stage of the journey
     * @return the textual representation of a stage as text (the departure
     * time, the station of departure, the platform (if it exists), the arrival
     * time, the station of arrival, the time of arrival, the platform
     * (if it exists)).
     */

    public static String formatLeg(Journey.Leg.Transport leg) {
        StringBuilder toFormatLeg = new StringBuilder();
        toFormatLeg.append(formatTime(leg.depTime()))
                .append(" ").
                append(leg.depStop().name());
        if (leg.depStop().platformName() != null) {
            toFormatLeg.append(" (voie ")
                    .append(leg.depStop().platformName())
                    .append(")");
        }
        toFormatLeg.append(" → ").
                append(leg.arrStop().name()).
                append(" (arr. ").
                append(formatTime(leg.arrTime()));
        if (leg.arrStop().platformName() != null) {
            toFormatLeg.append(" voie ").
                    append(leg.arrStop().platformName());
        }
        toFormatLeg.append(")");
        return toFormatLeg.toString();
    }

    /**
     * The representation of a stage's public transport that travels
     * in a specific direction
     *
     * @param transportLeg the stage's vehicle and direction
     * @return the textual representation of the public transport
     * and the direction that it travels in.
     */

    public static String formatRouteDestination(Journey.Leg.Transport transportLeg) {
        return transportLeg.route()
                + " Direction "
                + transportLeg.destination();
    }
}
