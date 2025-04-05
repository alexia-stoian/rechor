package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.timetable.mapped.Structure;

import java.nio.ByteBuffer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static ch.epfl.rechor.journey.PackedCriteria.hasDepMins;

/**
 * Checks if arguments are valid, if not, it throws a specific exception
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public final class Preconditions {
    /**
     * Checks if the given value is true
     *
     * @param shouldBeTrue (must be true)
     * @throws IllegalArgumentException if shouldBeTrue is false
     */
    public static void checkArgument(boolean shouldBeTrue) {
        if (!shouldBeTrue) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks if the given longitude and latitude are valid
     *
     * @param longitude (must be a rational number between -180 and 180)
     * @param latitude  (must be a rational number between -90 and 90)
     * @throws IllegalArgumentException if the given longitude is not a
     *                                  number between -180 and 180 or if
     *                                  the given latitude is not a number
     *                                  between -90 and 90
     */
    public static void checkArgument(double longitude, double latitude) {
        if (longitude > 180
                || longitude < -180
                || latitude < -90
                || latitude > 90) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks if time1 is before time2
     *
     * @param time1 the first given time
     * @param time2 the second given time
     * @throws IllegalArgumentException if the first time is not before the second time
     */
    public static void checkArgument(LocalDateTime time1, LocalDateTime time2) {
        if (time1.isBefore(time2)) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks that legs is not empty
     *
     * @param legs the given legs
     * @throws IllegalArgumentException if the list of legs is null,
     *                                  or if the legs on foot do not alternate
     *                                  with those by transport,
     *                                  or if for all legs except the first,
     *                                  the time of departure precedes the
     *                                  time of arrival of the previous one,
     *                                  or if for all legs except the first,
     *                                  the start stop is not identical to
     *                                  the finish stop of the previous one
     */

    public static void checkArgument(List<Journey.Leg> legs) {
        if (legs.isEmpty()) {
            throw new IllegalArgumentException();
        }
        for (int i = 1; i < legs.size(); i++) {
            if (legs.get(i - 1).getClass().equals(legs.get(i).getClass())) {
                throw new IllegalArgumentException();
            }
            if (legs.get(i).depTime().isBefore(legs.get(i - 1).arrTime())
                    && !legs.get(i).depStop().equals(legs.get(i-1).arrStop())){
                throw new IllegalArgumentException();
            }
            if (!legs.get(i).depStop().equals(legs.get(i - 1).arrStop())){
                throw new IllegalArgumentException();
            }
        }
    }

    /**
     * Checks that the arrival time are valid
     *
     * @param arrMins the given arrival time
     * @throws IllegalArgumentException if the arrival time is invalid
     */
    public static void checkArgument(int arrMins) {
        if (arrMins >= 2880 || arrMins < -240) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks if the given criteria includes a departure time
     *
     * @param criteria the given criteria
     * @throws IllegalArgumentException if the given criteria does not
     *                                  include a departure time
     */
    public static void checkArgument(long criteria) {
        if (!hasDepMins(criteria)) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks if one set of criteria has a departure time but the other does not
     *
     * @param criteria1 the first given criteria
     * @param criteria2 the second given criteria
     * @throws IllegalArgumentException if one set of criteria has a
     *                                  departure time but the other does not
     */
    public static void checkArgument(long criteria1, long criteria2) {
        if (!hasDepMins(criteria1) && hasDepMins(criteria2)) {
            throw new IllegalArgumentException();
        }
        if (!hasDepMins(criteria2) && hasDepMins(criteria1)) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks if the number of bytes in the "array" buffer is a multiple
     * of the total size of the structure
     *
     * @param structure the given structure
     * @param buffer    the given buffer
     * @throws IllegalArgumentException if the number of bytes in the
     *                                  "array" buffer is not a multiple
     *                                  of the total size of the structure
     */
    public static void checkArgument(Structure structure, ByteBuffer buffer) {
        if (buffer.capacity() % structure.totalSize() != 0) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks the combination of the components list and a boolean flag.
     *
     * @param components the given parameter
     * @throws IllegalArgumentException if the combination of the list
     *                                  and flag is logically inconsistent
     */
    public static void checkArgument(ArrayList<IcalBuilder.Component> components, boolean ok) {
        if (components.isEmpty() && ok) {
            throw new IllegalArgumentException();
        }
        if (!components.isEmpty() && !ok) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Checks if the fields are given in order.
     *
     * @param fields the given fields.
     * @throws IllegalArgumentException if the fields are not in order
     */
    public static void checkArgument(Structure.Field[] fields) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].index() != i) {
                throw new IllegalArgumentException();
            }
        }
    }
}
