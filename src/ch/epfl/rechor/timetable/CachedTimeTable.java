package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/**
 * Represents a timetable in which date-dependent data
 * (trips and connections) is cached.
 * This way, if this data is requested several times in a row
 * for the same date, it is not reloaded each time.
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public class CachedTimeTable implements TimeTable {
    private final TimeTable underlyingTimeTable;
    private Trips tripsCached;
    private Connections connectionsCached;
    private LocalDate dateCached;

    /**
     * Constructs an instance whose trips and connections
     * must be stored in a cache
     *
     * @param underlyingTimeTable the given timetable
     */
    public CachedTimeTable(TimeTable underlyingTimeTable) {
        this.underlyingTimeTable = underlyingTimeTable;
        this.connectionsCached = null;
        this.tripsCached = null;
    }

    /**
     * Returns the indexed stations of the timetable.
     *
     * @return the indexed stations of the timetable
     */
    @Override
    public Stations stations() {
        return underlyingTimeTable.stations();
    }

    /**
     * Returns the alternative indexed names of stations
     * of the timetable.
     *
     * @return the alternative indexed names of stations
     * of the timetable
     */
    @Override
    public StationAliases stationAliases() {
        return underlyingTimeTable.stationAliases();
    }

    /**
     * Returns the indexed tracks/platforms of the timetable.
     *
     * @return the indexed tracks/platforms of the timetable
     */
    @Override
    public Platforms platforms() {
        return underlyingTimeTable.platforms();
    }

    /**
     * Returns the indexed routes of the schedule.
     *
     * @return the indexed routes of the schedule
     */
    @Override
    public Routes routes() {
        return underlyingTimeTable.routes();
    }

    /**
     * Returns the indexed transfers of the timetable.
     *
     * @return the indexed transfers of the timetable
     */
    @Override
    public Transfers transfers() {
        return underlyingTimeTable.transfers();
    }

    /**
     * Returns the indexed trips of the active timetable
     * on the given day.
     *
     * @param date the given day
     * @return the indexed trips of the active timetable
     * on the given day
     */
    @Override
    public Trips tripsFor(LocalDate date) {
        if (dateCached != date) {
            tripsCached = underlyingTimeTable.tripsFor(date);
            connectionsCached = underlyingTimeTable.connectionsFor(date);
            dateCached = date;
        }
        return tripsCached;
    }

    /**
     * Returns the indexed connections of the active
     * timetable on the given day.
     *
     * @param date the given day
     * @return the indexed connections of the active
     * timetable on the given day
     */
    @Override
    public Connections connectionsFor(LocalDate date) {
        if (dateCached != date) {
            tripsCached = underlyingTimeTable.tripsFor(date);
            connectionsCached = underlyingTimeTable.connectionsFor(date);
            dateCached = date;
        }
        return connectionsCached;
    }

    /**
     * Returns true iff the given stop index is a station index
     * (and not a track or platform index).
     *
     * @param stopId the given stop index
     * @return true iff the given stop index is a station index
     * (and not a track or platform index)
     */
    @Override
    public boolean isStationId(int stopId) {
        return underlyingTimeTable.isStationId(stopId);
    }

    /**
     * Returns true iff the given stop index is a track or platform
     * index (and not a station index).
     *
     * @param stopId the given stop index
     * @return true iff the given stop index is a track or platform
     * index (and not a station index)
     */
    @Override
    public boolean isPlatformId(int stopId) {
        return underlyingTimeTable.isPlatformId(stopId);
    }

    /**
     * Returns the station index of the given index stop (which may
     * be the same if the stop in question is a station).
     *
     * @param stopId the given station index
     * @return the station index of the given index stop (which may
     * be the same if the stop in question is a station)
     */
    @Override
    public int stationId(int stopId) {
        return underlyingTimeTable.stationId(stopId);
    }

    /**
     * Returns the track or platform name of the given index stop,
     * or null if this stop is a station.
     *
     * @param stopId the given index stop
     * @return the track or platform name of the given index stop,
     * or null if this stop is a station
     */
    @Override
    public String platformName(int stopId) {
        return underlyingTimeTable.platformName(stopId);
    }

}
