package ch.epfl.rechor.timetable;

/**
 * Represents indexed tracks/ platforms
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public interface Platforms extends Indexed {
    /**
     * Returns the name of the track or platform
     *
     * @param id the given index
     * @return the name of the track or platform
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    String name(int id);

    /**
     * Returns the index of the station to which this track or platform belongs.
     *
     * @param id the given index
     * @return the index of the station to which this track or platform belongs
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int stationId(int id);
}
