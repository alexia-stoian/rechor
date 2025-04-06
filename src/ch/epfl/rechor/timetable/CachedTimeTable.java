package ch.epfl.rechor.timetable;

import java.time.LocalDate;

public class CachedTimeTable implements TimeTable{
    private Trips tripsCached;
    private Connections connectionsCached;
    private final TimeTable underlyingTimeTable;
    private LocalDate dateCached;

    private CachedTimeTable(TimeTable underlyingTimeTabletimeTable){
        this.underlyingTimeTable = underlyingTimeTabletimeTable;
        this.connectionsCached = null;
        this.tripsCached = null;
    }

    @Override
    public Stations stations() {
        return underlyingTimeTable.stations();
    }

    @Override
    public StationAliases stationAliases() {
        return underlyingTimeTable.stationAliases();
    }

    @Override
    public Platforms platforms() {
        return underlyingTimeTable.platforms();
    }

    @Override
    public Routes routes() {
        return underlyingTimeTable.routes();
    }

    @Override
    public Transfers transfers() {
        return underlyingTimeTable.transfers();
    }

    @Override
    public Trips tripsFor(LocalDate date) {
        if (dateCached != date)
        {
            tripsCached = underlyingTimeTable.tripsFor(date);
            dateCached = date;
        }
        return tripsCached;
    }

    @Override
    public Connections connectionsFor(LocalDate date) {
        if (dateCached != date)
        {
            connectionsCached = underlyingTimeTable.connectionsFor(date);
            dateCached = date;
        }
        return connectionsCached;
    }

    @Override
    public boolean isStationId(int stopId) {
        return underlyingTimeTable.isStationId(stopId);
    }

    @Override
    public boolean isPlatformId(int stopId) {
        return underlyingTimeTable.isPlatformId(stopId);
    }

    @Override
    public int stationId(int stopId) {
        return underlyingTimeTable.stationId(stopId);
    }

    @Override
    public String platformName(int stopId) {
        return underlyingTimeTable.platformName(stopId);
    }

}
