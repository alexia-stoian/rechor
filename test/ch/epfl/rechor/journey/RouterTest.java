package ch.epfl.rechor.journey;

import ch.epfl.rechor.journey.*;
import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import com.sun.security.jgss.GSSUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.NoSuchElementException;

public class RouterTest {

    public static void main(String[] args) throws IOException {
        long tStart = System.nanoTime();

        TimeTable timeTable =
                new CachedTimeTable(FileTimeTable.in(Path.of("timetable")));
        Stations stations = timeTable.stations();
        LocalDate date = LocalDate.of(2025, Month.APRIL, 15);
        int depStationId = stationId(stations, "Lausanne");
        int arrStationId = stationId(stations, "Gruyères");
        //int arrStationId = stationId(stations, "Lausanne, Bellerive");

        Router router = new Router(timeTable);
        Profile profile = router.profile(date, arrStationId);
        System.out.println(timeTable.stations().name(profile.arrStationId()));

        Journey journey = JourneyExtractor
                .journeys(profile, depStationId)
                .get(36);
        System.out.println(journey.depStop().name());
        System.out.println(JourneyIcalConverter.toIcalendar(journey));

        double elapsed = (System.nanoTime() - tStart) * 1e-9;
        System.out.printf("Temps écoulé : %.3f s%n", elapsed);

    }
    private static int stationId(Stations stations, String name) {
        for (var i = 0; i < stations.size(); i += 1)
            if (stations.name(i).equals(name)) return i;
        throw new NoSuchElementException();
    }



}