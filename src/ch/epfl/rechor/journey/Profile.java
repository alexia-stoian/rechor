package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a profile
 *
 * @param timeTable    the time to which the profile corresponds
 * @param date         the date to which the profile corresponds
 * @param arrStationId the index of the arrival station to which the profile corresponds
 * @param stationFront the table of the Pareto boundaries of all stations, which contains,
 *                     at a given index, the border of the station of the same index
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public record Profile(TimeTable timeTable,
                      LocalDate date,
                      int arrStationId,
                      List<ParetoFront> stationFront) {
    /**
     * A profile is constructed
     *
     * @see Profile
     */
    public Profile {
        stationFront = List.copyOf(stationFront);
    }

    /**
     * Returns the connections corresponding to the profile, which are simply those of
     * the timetable, on the date to which the profile corresponds.
     *
     * @return the connections corresponding to the profile, which are simply those of
     * the timetable, on the date to which the profile corresponds
     */
    public Connections connections() {
        return timeTable.connectionsFor(date);
    }

    /**
     * Returns the trips corresponding to the profile, which are simply those of
     * the timetable, on the date to which the profile corresponds.
     *
     * @return the trips corresponding to the profile, which are simply those of
     * the timetable, on the date to which the profile corresponds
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
        return stationFront.get(stationId);
    }

    /**
     * A profile builder.
     */
    public final static class Builder {
        ParetoFront.Builder[] stations;
        ParetoFront.Builder[] trips;
        TimeTable timeTable;
        LocalDate date;
        int arrStationId;

        /**
         * Builds a profile builder for the given schedule, date and destination station.
         *
         * @param timeTable    the given timeTable
         * @param date         the given date
         * @param arrStationId the given arrival station index
         */
        public Builder(TimeTable timeTable, LocalDate date, int arrStationId) {
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;
            stations = new ParetoFront.Builder[timeTable.stations().size()];
            trips = new ParetoFront.Builder[timeTable.tripsFor(date).size()];
        }

        /**
         * Returns the Pareto border builder for the given index station, which is null
         * if no call to setForStation has been made previously for that station
         *
         * @param stationId the given station index
         * @return the Pareto border builder for the given index station, which is null
         * if no call to setForStation has been made previously for that station
         * @throws IndexOutOfBoundsException if the index is invalid
         */
        public ParetoFront.Builder forStation(int stationId) {
            return stations[stationId];
        }

        /**
         * Associates the given Pareto border builder with the given index station.
         *
         * @param stationId the given station index
         * @param builder   the given builder
         * @throws IndexOutOfBoundsException if the index is invalid
         */
        public void setForStation(int stationId, ParetoFront.Builder builder) {
            stations[stationId] = builder;
        }

        /**
         * Returns the Pareto border builder for the given index trip, which is null
         * if no call to setForTrip has been made previously for that trip
         *
         * @param tripId the given trip index
         * @return the Pareto border builder for the given index trip, which is null
         * if no call to setForStation has been made previously for that trip
         * @throws IndexOutOfBoundsException if the index is invalid
         */
        public ParetoFront.Builder forTrip(int tripId) {
            return trips[tripId];
        }

        /**
         * Associates the given Pareto border builder with the given index trip.
         *
         * @param tripId  the given station index
         * @param builder the given builder
         * @throws IndexOutOfBoundsException if the index is invalid
         */
        public void setForTrip(int tripId, ParetoFront.Builder builder) {
            trips[tripId] = builder;
        }

        /**
         * Returns the simple profile — without the Pareto boundaries corresponding
         * to the races — under construction.
         *
         * @return the simple profile — without the Pareto boundaries corresponding
         * to the races — under construction
         */
        public Profile build() {
            List<ParetoFront> fin = new ArrayList<>();
            for (ParetoFront.Builder builder : stations) {
                fin.add(builder != null ? builder.build() : ParetoFront.EMPTY);
            }
            return new Profile(timeTable, date, arrStationId, fin);
        }
    }

}
