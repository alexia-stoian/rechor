package ch.epfl.rechor.timetable;

/**
 * Represents alternative station names
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public interface StationAliases extends Indexed {
    /**
     * Returns the given alternative index name.
     *
     * @param id the given index
     * @return the given alternative index name
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    String alias(int id);

    /**
     * Returns the name of the station to which the given index
     * alternative name corresponds.
     *
     * @param id the given index
     * @return the name of the station to which the given index
     * alternative name corresponds
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    String stationName(int id);
}
