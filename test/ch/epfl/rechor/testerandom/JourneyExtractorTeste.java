//package ch.epfl.rechor.testerandom;
//
//import ch.epfl.rechor.journey.*;
//import ch.epfl.rechor.timetable.Stations;
//import ch.epfl.rechor.timetable.TimeTable;
//import ch.epfl.rechor.timetable.mapped.FileTimeTable;
//import org.junit.jupiter.api.Test;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.time.LocalDate;
//import java.time.Month;
//import java.util.Arrays;
//import java.util.List;
//import java.util.NoSuchElementException;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//public class JourneyExtractorTeste {
//
//
//    private static int stationId(Stations stations, String name) {
//        for (var i = 0; i < stations.size(); i += 1)
//            if (stations.name(i).equals(name)) return i;
//        throw new NoSuchElementException();
//    }
//
//    Profile readProfile(TimeTable timeTable, LocalDate date, int arrStationId) throws IOException {
//        Path path = Path.of("profile_" + date + "_" + arrStationId + ".txt");
//        try (BufferedReader r = Files.newBufferedReader(path)) {
//            Profile.Builder profileB = new Profile.Builder(timeTable, date, arrStationId);
//            int stationId = -1;
//            String line;
//            while ((line = r.readLine()) != null) {
//                stationId += 1;
//                if (line.isEmpty()) continue;
//                ParetoFront.Builder frontB = new ParetoFront.Builder();
//                for (String t : line.split(","))
//                    frontB.add(Long.parseLong(t, 16));
//                profileB.setForStation(stationId, frontB);
//            }
//            return profileB.build();
//        }
//    }
//
//    @Test
//    void journeysWorksOnClassicInput() throws IOException {
//
//        TimeTable t = FileTimeTable.in(Path.of("timetable"));
//        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
//        Profile p = readProfile(t, date, 11486);
//        List<Journey> js = JourneyExtractor.journeys(p, 7872);
//        String j = JourneyIcalConverter.toIcalendar(js.get(32));
//        String[] lines = j.split("\n");
//        String partialJ = String.join("\n", Arrays.copyOfRange(lines, 8, 14));
//        System.out.println(js.get(32).arrTime());
//
//        String expected = "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" + "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \r\n" + " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\r\n" + " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n" + " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n" + " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n";
//
//        assertEquals(expected.trim(), partialJ.trim());
//    }
//
//    @Test
//    void journeysWorksOnFirstFootInput() throws IOException {
//
//        TimeTable t = FileTimeTable.in(Path.of("timetable"));
//        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
//        Profile p = readProfile(t, date, 11486);
//        List<Journey> js = JourneyExtractor.journeys(p, 7874);
//        String j = JourneyIcalConverter.toIcalendar(js.get(32));
//        String[] lines = j.split("\n");
//        String partialJ = String.join("\n", Arrays.copyOfRange(lines, 8, 15));
//        System.out.println(js.get(32).arrTime());
//
//        String expected = "SUMMARY:Ecublens VD, EPFL (bus) → Gruyères\r\n" + "DESCRIPTION:trajet à pied (2 min)\\n16h13 Ecublens VD, EPFL → Renens VD, gar\r\n" + " e (arr. 16h19)\\ntrajet à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne\r\n" + "  (arr. 16h33 voie 5)\\nchangement (5 min)\\n16h40 Lausanne (voie 1) → Romont\r\n" + "  FR (arr. 17h13 voie 2)\\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bu\r\n" + " lle (arr. 17h41 voie 2)\\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyèr\r\n" + " es (arr. 17h57 voie 2)";
//
//        assertEquals(expected.trim(), partialJ.trim());
//    }
//
//    @Test
//    void journeyWalkingtostations() throws IOException {
//
//        TimeTable t = FileTimeTable.in(Path.of("timetable"));
//        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
//        System.out.println("ok1");
//        int firstStation = stationId(t.stations(), "Gruyères");
//        System.out.println("ok2");
//
//        Profile p = readProfile(t, date, firstStation);
//        System.out.println("ok1");
//        firstStation = stationId(t.stations(), "Ecublens VD, EPFL");
//        List<Journey> js = JourneyExtractor.journeys(p, firstStation);
//        String j = JourneyIcalConverter.toIcalendar(js.get(32));
//        String[] lines = j.split("\n");
//        String partialJ = String.join("\n", Arrays.copyOfRange(lines, 8, 15));
//
//        String expected = "SUMMARY:Ecublens VD, EPFL (bus) → Gruyères\r\n" + "DESCRIPTION:trajet à pied (2 min)\\n16h13 Ecublens VD, EPFL → Renens VD, gar\r\n" + " e (arr. 16h19)\\ntrajet à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne\r\n" + "  (arr. 16h33 voie 5)\\nchangement (5 min)\\n16h40 Lausanne (voie 1) → Romont\r\n" + "  FR (arr. 17h13 voie 2)\\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bu\r\n" + " lle (arr. 17h41 voie 2)\\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyèr\r\n" + " es (arr. 17h57 voie 2)";
//
//        assertEquals(expected.trim(), partialJ.trim());
//    }
//
//
//}