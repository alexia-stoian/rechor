package ch.epfl.rechor.timetable;

import ch.epfl.rechor.journey.Vehicle;

/**
 * Represents indexed public transport lines
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public interface Routes extends Indexed {
    /**
     * Returns the type of vehicle serving the given index line
     *
     * @param id the given index
     * @return the type of vehicle serving the given index line
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    Vehicle vehicle(int id);

    /**
     * Returns the name of the given index line
     *
     * @param id the given index
     * @return the name of the given index line
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    String name(int id);
}
