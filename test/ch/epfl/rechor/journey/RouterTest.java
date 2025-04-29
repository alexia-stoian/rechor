package ch.epfl.rechor.journey;

import ch.epfl.rechor.journey.*;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.NoSuchElementException;

public class RouterTest {

    public static void main(String[] args) throws IOException {
        Profile profile = createProfile();
        var timeTable = FileTimeTable.in(Path.of("timetable"));
//        int departure = stationId(timeTable, "Ecublens VD, UNIL-Sorge");
        int departure = stationId(timeTable, "Ecublens VD, EPFL");

        System.out.println(departure);
        System.out.println(profile.forStation(departure));

    }
    private static Profile createProfile() throws IOException {
        var timeTable = FileTimeTable.in(Path.of("timetable"));
        var date = LocalDate.of(2025, Month.APRIL, 1);
        var arrStationId = stationId(timeTable, "Gruyères");

        Router router = new Router(timeTable);
        return router.profile(date, arrStationId);
    }
    private static int stationId(TimeTable timeTable, String name) {
        var stations = timeTable.stations();
        for (var i = 0; i < stations.size(); i += 1)
            if (stations.name(i).equals(name)) return i;
        throw new NoSuchElementException();
    }



}