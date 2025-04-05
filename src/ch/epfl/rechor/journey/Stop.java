package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.util.Objects;

/**
 * Represents a public transport stop
 *
 * @param name         the name of the stop, or the name of the station
 *                     to which the stop belongs if it represents a track or platform
 * @param platformName the name of the track or platform of the stop,
 *                     or null if the stop corresponds to a station
 * @param longitude    the longitude of the position of the stop, in degrees
 * @param latitude     the latitude of the position of the stop, in degrees
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public record Stop(String name,
                   String platformName,
                   double longitude,
                   double latitude) {
    /**
     * A stop is constructed
     *
     * @throws NullPointerException     if name is null
     * @throws IllegalArgumentException if longitude is not between ±180° (inclusive)
     *                                  or if latitude is not between ±90° (inclusive)
     * @see Stop
     */
    public Stop {
        Objects.requireNonNull(name);
        Preconditions.checkArgument(longitude, latitude);
    }
}
