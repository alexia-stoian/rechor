package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Vehicle;
import javafx.scene.image.Image;

import java.util.EnumMap;
import java.util.Map;

/**
 * Gives access to images (icons) representing
 * the different vehicles (of type Vehicle)
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public class VehicleIcons {
    private static final Map<Vehicle, Image> vehicleIcons
            = new EnumMap<>(Vehicle.class);

    /**
     * Private constructor for non instantiable
     */
    private VehicleIcons() {
    }

    /**
     * Returns the same JavaFX image instance of the
     * vehicle parameter
     *
     * @param vehicle the given vehicle
     * @return the corresponding JavaFX image of the
     * given vehicle
     */
    public static Image iconFor(Vehicle vehicle) {
        return vehicleIcons.computeIfAbsent(vehicle,
                k -> new Image(vehicle.name() + ".png"));
    }
}
