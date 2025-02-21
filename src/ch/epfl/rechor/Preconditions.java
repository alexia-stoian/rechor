/**
 * Checks if arguments are valid, if not it throws a specific error
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor;

import java.time.LocalDateTime;

public final class Preconditions {
    /**
     * Checks if the given value is true
     *
     * @param shouldBeTrue (must be true)
     * @throws IllegalArgumentException if shouldBeTrue is false
     */
    public static void checkArgument(boolean shouldBeTrue) {
        if (!shouldBeTrue) throw new IllegalArgumentException();
    }

    /**
     * Checks if the given longitude and latitue are valid
     *
     * @param longitude (must be a rational number between -180 and 180)
     * @param latitude  (must be a rational number between -90 and 90)
     * @throws IllegalArgumentException if the given longitude is not a number between -180 and 180 or
     *                                  if the given latitude is not a number between -90 and 90
     */
    public static void checkArgument(double longitude, double latitude) {
        if (longitude > 180 || longitude < -180 || latitude < -90 || latitude > 90)
            throw new IllegalArgumentException();
    }

    /**
     * Checks if the given depature time is before the arrival time
     *
     * @param arrTime the time of arrival
     * @param depTime the time of departure
     * @throws IllegalArgumentException if the departure time is not before the arrival time
     */
    public static void checkArgument(LocalDateTime arrTime, LocalDateTime depTime) {
        if (arrTime.isBefore(depTime)) throw new IllegalArgumentException();
    }
    public static void checkArgument(LocalDateTime arrTime, LocalDateTime depTime)
    {
        if(arrTime.isBefore(depTime))
            throw new IllegalArgumentException();
    }
    public static void checkArgument(LocalDateTime arrTime, LocalDateTime depTime)
    {
        if(arrTime.isBefore(depTime))
            throw new IllegalArgumentException();
    }

}
