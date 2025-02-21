/**
 * The different types of Vehicles used in the public transportation
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor.journey;

import java.util.List;

public enum Vehicle {
    TRAM, METRO, TRAIN, BUS, FERRY, AERIAL_LIFT, FUNICULAR;
    /**
     * Contains all types of vehicles
     */
    public static final List<Vehicle> ALL = List.of(values());
}
