package ch.epfl.rechor.timetable;

/**
 * Represents indexed public transport trips
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public interface Trips extends Indexed {
    /**
     * Returns the index of the line to which the given index trip belongs.
     *
     * @param id the given index
     * @return the index of the line to which the given index trip belongs
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int routeId(int id);

    /**
     * Returns the name of the final destination of the trip.
     *
     * @param id the given index
     * @return the name of the final destination of the trip
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    String destination(int id);
}
