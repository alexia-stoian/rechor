/**
 * A Stop includes the station and the platform name and its location
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.util.Objects;

public record Stop(String name, String platformName, double longitude, double latitude) {
    public Stop {
        Objects.requireNonNull(name);
        Preconditions.checkArgument(longitude, latitude);
    }
}
