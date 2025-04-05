package ch.epfl.rechor.timetable;

import java.util.NoSuchElementException;

/**
 * Represents indexed changes
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public interface Transfers extends Indexed {
    /**
     * Returns the index of the departure station of the given index change
     *
     * @param id the given index
     * @return the index of the departure station of the given index change
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int depStationId(int id);

    /**
     * Returns the duration, in minutes, of the given index change.
     *
     * @param id the given index
     * @return the duration, in minutes, of the given index change
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int minutes(int id);

    /**
     * Returns the packed range of indexes of changes whose arrival
     * station is that of the given index.
     *
     * @param stationId the given index
     * @return the packed range of indexes of changes whose arrival
     * station is that of the given index
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    int arrivingAt(int stationId);

    /**
     * Returns the duration, in minutes, of the change between the
     * two stations of given indexes.
     *
     * @param depStationId the given index of the departure station
     * @param arrStationId the given index of the arrival station
     * @return the duration, in minutes, of the change between the
     * two stations of given indexes
     * @throws IndexOutOfBoundsException if the indexes are invalid,
     *                                   not in the size returned by size()
     * @throws NoSuchElementException    if no change is possible between
     *                                   these two stations.
     */
    int minutesBetween(int depStationId, int arrStationId);
}
