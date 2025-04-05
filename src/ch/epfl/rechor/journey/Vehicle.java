package ch.epfl.rechor.journey;

import java.util.List;

/**
 * Represents the different types of vehicles used in the public transportation.
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public enum Vehicle {
    TRAM,
    METRO,
    TRAIN,
    BUS,
    FERRY,
    AERIAL_LIFT,
    FUNICULAR;
    /**
     * An immutable list containing all the values of the enumerated type,
     * in the order in which they were set
     */
    public static final List<Vehicle> ALL = List.of(values());
}
