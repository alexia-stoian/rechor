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

public record FileTimeTable (Path directory,
                             List<String> stringTable,
                             Stations stations,
                             StationAliases stationAliases,
                             Platforms platforms,
                             Routes routes,
                             Transfers transfers) implements TimeTable {


    public static TimeTable in(Path directory) throws IOException{
        Path strings = directory.resolve("string.txt");
        List<String> stringTable = List.copyOf(Files.readAllLines(strings, StandardCharsets.ISO_8859_1));

        FileChannel channelForStations = FileChannel.open(directory.resolve("stations.bin"));
        Stations stations = new BufferedStations(stringTable, channelForStations.map(READ_ONLY, 0, channelForStations.size()));

        FileChannel channelForStationsAliases = FileChannel.open(directory.resolve("station-aliases.bin"));
        StationAliases stationAliases = new BufferedStationAliases(stringTable, channelForStationsAliases.map(READ_ONLY, 0, channelForStationsAliases.size()));

        FileChannel channelForPlatforms = FileChannel.open(directory.resolve("platforms.bin"));
        Platforms platforms = new BufferedPlatforms(stringTable, channelForPlatforms.map(READ_ONLY, 0, channelForPlatforms.size()));

        FileChannel channelForRoutes = FileChannel.open(directory.resolve("routes.bin"));
        Routes routes = new BufferedRoutes(stringTable, channelForRoutes.map(READ_ONLY, 0, channelForRoutes.size()));

        FileChannel channelForTransfers = FileChannel.open(directory.resolve("transfers.bin"));
        Transfers transfers = new BufferedTransfers(channelForTransfers.map(READ_ONLY, 0, channelForTransfers.size()));

        return new FileTimeTable(strings, stringTable, stations, stationAliases, platforms, routes, transfers);
    }


    @Override
    public Stations stations() {
        return stations;
    }

    @Override
    public StationAliases stationAliases() {
        return stationAliases;
    }

    @Override
    public Platforms platforms() {
        return platforms;
    }

    @Override
    public Routes routes() {
        return routes;
    }

    @Override
    public Transfers transfers() {
        return transfers;
    }

    @Override
    public Trips tripsFor(LocalDate date) {
        try {
            FileChannel channelForTrips = FileChannel.open(directory.resolve("trips.bin"));
            ByteBuffer buffer = channelForTrips.map(READ_ONLY, 0, channelForTrips.size());
            return new BufferedTrips(stringTable, buffer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Connections connectionsFor(LocalDate date) {
        try {
            FileChannel channelForConnections = FileChannel.open(directory.resolve("connections.bin"));
            FileChannel channelForConnections_Succ = FileChannel.open(directory.resolve("connections-succ.bin"));

            ByteBuffer byteBuffer = channelForConnections.map(READ_ONLY, 0, channelForConnections.size());
            ByteBuffer succBuffer = channelForConnections_Succ.map(READ_ONLY, 0, channelForConnections_Succ.size());

            return new BufferedConnections(byteBuffer, succBuffer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
