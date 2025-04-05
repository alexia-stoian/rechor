package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/**
 * Represents a public transport timetable
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public interface TimeTable {
    /**
     * Returns the indexed stations of the timetable.
     *
     * @return the indexed stations of the timetable
     */
    Stations stations();

    /**
     * Returns the alternative indexed names of stations of the timetable.
     *
     * @return the alternative indexed names of stations of the timetable
     */
    StationAliases stationAliases();

    /**
     * Returns the indexed tracks/platforms of the timetable.
     *
     * @return the indexed tracks/platforms of the timetable
     */
    Platforms platforms();

    /**
     * Returns the indexed routes of the schedule.
     *
     * @return the indexed routes of the schedule
     */
    Routes routes();

    /**
     * Returns the indexed transfers of the timetable.
     *
     * @return the indexed transfers of the timetable
     */
    Transfers transfers();

    /**
     * Returns the indexed trips of the active timetable on the given day.
     *
     * @param date the given day
     * @return the indexed trips of the active timetable on the given day
     */
    Trips tripsFor(LocalDate date);

    /**
     * Returns the indexed connections of the active timetable on the given day.
     *
     * @param date the given day
     * @return the indexed connections of the active timetable on the given day
     */
    Connections connectionsFor(LocalDate date);

    /**
     * Returns true iff the given stop index is a station index
     * (and not a track or platform index).
     *
     * @param stopId the given stop index
     * @return true iff the given stop index is a station index
     * (and not a track or platform index)
     */
    default boolean isStationId(int stopId) {
        return stopId < stations().size();
    }

    /**
     * Returns true iff the given stop index is a track or platform
     * index (and not a station index).
     *
     * @param stopId the given stop index
     * @return true iff the given stop index is a track or platform
     * index (and not a station index)
     */
    default boolean isPlatformId(int stopId) {
        return stopId >= stations().size();
    }

    /**
     * Returns the station index of the given index stop (which may
     * be the same if the stop in question is a station).
     *
     * @param stopId the given station index
     * @return the station index of the given index stop (which may
     * be the same if the stop in question is a station)
     */
    default int stationId(int stopId) {
        if (isStationId(stopId)) return stopId;
        return platforms().stationId(stopId - stations().size());
    }

    /**
     * Returns the track or platform name of the given index stop,
     * or null if this stop is a station.
     *
     * @param stopId the given index stop
     * @return the track or platform name of the given index stop,
     * or null if this stop is a station
     */
    default String platformName(int stopId) {
        if (isPlatformId(stopId)){
            return platforms().name(stopId - stations().size());
        }
        return null;
    }
}
