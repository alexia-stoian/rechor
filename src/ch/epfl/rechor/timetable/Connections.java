package ch.epfl.rechor.timetable;

/**
 * Represents indexed connections
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public interface Connections extends Indexed {
    /**
     * Returns the index of the starting stop of the given index connection, if such
     * an index is less than the number of stations existing in the timetable, then it
     * represents a station index. Otherwise, it represents a track or platform index,
     * which can be calculated by subtracting the number of stations existing in the
     * timetable from the stop index.
     *
     * @param id the given index
     * @return the index of the starting stop of the given index connection
     * @throws IndexOutOfBoundsException if the index is invalid, not in the size
     *                                   returned by size()
     */
    int depStopId(int id);

    /**
     * Returns the start time of the given index connection, expressed in minutes
     * after midnight.
     *
     * @param id the given index
     * @return the start time of the given index connection, expressed in minutes
     * after midnight
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int depMins(int id);

    /**
     * Returns the index of the arrival stop of the given index connection,
     * if such an index is less than the number of stations existing in the timetable,
     * then it represents a station index. Otherwise, it represents a track or
     * platform index, which can be calculated by subtracting the number of stations
     * existing in the timetable from the stop index.
     *
     * @param id the given index
     * @return the index of the arrival stop of the given index connection
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int arrStopId(int id);

    /**
     * Returns the arrival time of the given index connection,
     * expressed in minutes after midnight.
     *
     * @param id the given index
     * @return the arrival time of the given index connection,
     * expressed in minutes after midnight
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int arrMins(int id);

    /**
     * Returns the index of the race to which the given index connection belongs
     *
     * @param id the given index
     * @return the index of the line to which the given index connection belongs
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int tripId(int id);

    /**
     * Returns the position of the link with the given index in the journey
     * to which it belongs, the first connection in a trip has index 0.
     *
     * @param id the given index
     * @return the position of the link with the given index in the journey
     * to which it belongs, the first connection in a trip has index 0.
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int tripPos(int id);

    /**
     * Returns the index of the connection following the one with the given
     * index in the trip to which it belongs, or the index of the first
     * connection in the trip if the connection with the given index is
     * the last in the trip.
     *
     * @param id the given index
     * @return the index of the connection following the one with the given
     * index in the trip to which it belongs, or the index of the first
     * connection in the trip if the connection with the given index
     * is the last in the trip.
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int nextConnectionId(int id);
}
