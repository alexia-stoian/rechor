/**
 * Represents a profile
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDate;
import java.util.List;

/**
 * @param timeTable    the time to which the profile corresponds
 * @param date         the date to which the profile corresponds
 * @param arrStationId the index of the arrival station to which the profile corresponds
 * @param stationFront the table of the Pareto boundaries of all stations, which contains,
 *                     at a given index, the border of the station of the same index
 */
public record Profile(TimeTable timeTable, LocalDate date, int arrStationId, List<ParetoFront> stationFront) {
    /**
     * A profile is constructed
     *
     * @param timeTable    the time to which the profile corresponds
     * @param date         the date to which the profile corresponds
     * @param arrStationId the index of the arrival station to which the profile corresponds
     * @param stationFront the table of the Pareto boundaries of all stations, which contains,
     *                     at a given index, the border of the station of the same index
     */
    public Profile {
        stationFront = List.copyOf(stationFront);
    }

    /**
     * Returns the connections corresponding to the profile, which are simply those of the timetable,
     * on the date to which the profile corresponds.
     *
     * @return the connections corresponding to the profile, which are simply those of the timetable,
     * on the date to which the profile corresponds
     */
    public Connections connections() {
        return timeTable.connectionsFor(date);
    }

    /**
     * Returns the trips corresponding to the profile, which are simply those of the timetable,
     * on the date to which the profile corresponds.
     *
     * @return the trips corresponding to the profile, which are simply those of the timetable,
     * on the date to which the profile corresponds
     */
    public Trips trips() {
        return timeTable.tripsFor(date);
    }

    /**
     * Returns the Pareto boundary for the station of a given index.
     *
     * @param stationId the given station index
     * @return the Pareto boundary for the station of a given index
     * @throws IndexOutOfBoundsException if the given index is invalid
     */
    public ParetoFront forStation(int stationId) {
        if (stationId < 0 || stationId >= stationFront.size()) throw new IndexOutOfBoundsException();
        return stationFront.get(stationId);
    }

}
