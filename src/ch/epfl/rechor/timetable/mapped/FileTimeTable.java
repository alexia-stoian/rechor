package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static java.nio.channels.FileChannel.MapMode.READ_ONLY;

/**
 * Represents a public transport schedule whose (flattened)
 * data is stored in files
 *
 * @param directory      the path to the folder containing the time data files
 * @param stringTable    the string table
 * @param stations       the train stations
 * @param stationAliases the alternative station names
 * @param platforms      the tracks/platforms
 * @param routes         the routes
 * @param transfers      the transfers
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public record FileTimeTable(Path directory,
                            List<String> stringTable,
                            Stations stations,
                            StationAliases stationAliases,
                            Platforms platforms,
                            Routes routes, Transfers transfers) implements TimeTable {

    /**
     * Returns a new instance of FileTimeTable whose flattened data was
     * obtained from the files in the folder whose path is given.
     *
     * @param directory the folder whose path is given
     * @return a new instance of FileTimeTable whose flattened data was
     * obtained from the files in the folder whose path is given
     * @throws IOException if there is an input/output error
     */
    public static TimeTable in(Path directory) throws IOException {
        Path strings = directory.resolve("strings.txt");
        List<String> stringTable = List.copyOf(Files.readAllLines
                (strings, StandardCharsets.ISO_8859_1));

        FileChannel channelForStations =
                FileChannel.open(directory.resolve("stations.bin"));
        Stations stations =
                new BufferedStations(stringTable, channelForStations.map
                        (READ_ONLY, 0, channelForStations.size()));

        FileChannel channelForStationsAliases =
                FileChannel.open(directory.resolve("station-aliases.bin"));
        StationAliases stationAliases =
                new BufferedStationAliases(stringTable, channelForStationsAliases.map
                        (READ_ONLY, 0, channelForStationsAliases.size()));

        FileChannel channelForPlatforms =
                FileChannel.open(directory.resolve("platforms.bin"));
        Platforms platforms =
                new BufferedPlatforms(stringTable, channelForPlatforms.map
                        (READ_ONLY, 0, channelForPlatforms.size()));

        FileChannel channelForRoutes =
                FileChannel.open(directory.resolve("routes.bin"));
        Routes routes =
                new BufferedRoutes(stringTable, channelForRoutes.map
                        (READ_ONLY, 0, channelForRoutes.size()));

        FileChannel channelForTransfers =
                FileChannel.open(directory.resolve("transfers.bin"));
        Transfers transfers =
                new BufferedTransfers(channelForTransfers.map
                        (READ_ONLY, 0, channelForTransfers.size()));

        return new FileTimeTable(directory, stringTable, stations,
                stationAliases, platforms, routes, transfers);
    }

    /**
     * Returns the indexed stations of the timetable.
     *
     * @return the indexed stations of the timetable
     */
    @Override
    public Stations stations() {
        return stations;
    }

    /**
     * Returns the alternative indexed names of stations of the timetable.
     *
     * @return the alternative indexed names of stations of the timetable
     */
    @Override
    public StationAliases stationAliases() {
        return stationAliases;
    }

    /**
     * Returns the indexed tracks/platforms of the timetable.
     *
     * @return the indexed tracks/platforms of the timetable
     */
    @Override
    public Platforms platforms() {
        return platforms;
    }

    /**
     * Returns the indexed routes of the schedule.
     *
     * @return the indexed routes of the schedule
     */
    @Override
    public Routes routes() {
        return routes;
    }

    /**
     * Returns the indexed transfers of the timetable.
     *
     * @return the indexed transfers of the timetable
     */
    @Override
    public Transfers transfers() {
        return transfers;
    }

    /**
     * Returns the indexed trips of the active timetable on the given day.
     *
     * @param date the given day
     * @return the indexed trips of the active timetable on the given day
     * @throws UncheckedIOException if an I/O error occurs
     *                              while accessing the file
     */
    @Override
    public Trips tripsFor(LocalDate date) {
        try {
            Path newPath = Path.of(date.toString(), "trips.bin");
            FileChannel channelForTrips =
                    FileChannel.open(directory.resolve(newPath));
            ByteBuffer buffer =
                    channelForTrips.map
                            (READ_ONLY, 0, channelForTrips.size());

            return new BufferedTrips(stringTable, buffer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Returns the indexed connections of the active timetable
     * on the given day.
     *
     * @param date the given day
     * @return the indexed connections of the active timetable
     * on the given day
     * @throws UncheckedIOException if an I/O error occurs
     *                              while accessing the file
     */
    @Override
    public Connections connectionsFor(LocalDate date) {
        try {
            Path newPath0 = Path.of(date.toString(), "connections.bin");
            Path newPath1 = Path.of(date.toString(), "connections-succ.bin");

            FileChannel channelForConnections =
                    FileChannel.open(directory.resolve(newPath0));
            FileChannel channelForConnections_Succ =
                    FileChannel.open(directory.resolve(newPath1));

            ByteBuffer byteBuffer =
                    channelForConnections.map
                            (READ_ONLY, 0, channelForConnections.size());
            ByteBuffer succBuffer =
                    channelForConnections_Succ.map
                            (READ_ONLY, 0, channelForConnections_Succ.size());

            return new BufferedConnections(byteBuffer, succBuffer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
