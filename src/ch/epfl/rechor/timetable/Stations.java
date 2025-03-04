/**
 * Represents indexed stations
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor.timetable;

public interface Stations extends Indexed {
    /**
     * Returns the name of the given index station.
     *
     * @param id the given index
     * @return the name of the given index station
     * @throws IndexOutOfBoundsException if the index is invalid, not in the size returned by size()
     */
    String name(int id);

    /**
     * Returns the longitude, in degrees, of the given index station.
     *
     * @param id the given index
     * @return the longitude, in degrees, of the given index station
     * @throws IndexOutOfBoundsException if the index is invalid, not in the size returned by size()
     */
    double longitude(int id);

    /**
     * Returns the latitude, in degrees, of the given index station.
     *
     * @param id the given index
     * @return the latitude, in degrees, of the given index station
     * @throws IndexOutOfBoundsException if the index is invalid, not in the size returned by size()
     */
    double latitude(int id);
}
