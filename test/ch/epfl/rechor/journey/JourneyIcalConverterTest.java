package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class JourneyIcalConverterTest {
    private static Journey exampleJourney() {
        var s1 = new Stop("Ecublens VD, EPFL", null, 6.566141, 46.522196);
        var s2 = new Stop("Renens VD, gare", null, 6.578519, 46.537619);
        var s3 = new Stop("Renens VD", "4", 6.578935, 46.537042);
        var s4 = new Stop("Lausanne", "5", 6.629092, 46.516792);
        var s5 = new Stop("Lausanne", "1", 6.629092, 46.516792);
        var s6 = new Stop("Romont FR", "2", 6.911811, 46.693508);

        var d = LocalDate.of(2025, Month.FEBRUARY, 18);
        var l1 = new Journey.Leg.Transport(
                s1,
                d.atTime(16, 13),
                s2,
                d.atTime(16, 19),
                List.of(),
                Vehicle.METRO,
                "m1",
                "Renens VD, gare");

        var l2 = new Journey.Leg.Foot(s2, d.atTime(16, 19), s3, d.atTime(16, 22));

        var l3 = new Journey.Leg.Transport(
                s3,
                d.atTime(16, 26),
                s4,
                d.atTime(16, 33),
                List.of(),
                Vehicle.TRAIN,
                "R4",
                "Bex");

        var l4 = new Journey.Leg.Foot(s4, d.atTime(16, 33), s5, d.atTime(16, 38));

        var l5 = new Journey.Leg.Transport(
                s5,
                d.atTime(16, 40),
                s6,
                d.atTime(17, 13),
                List.of(),
                Vehicle.TRAIN,
                "IR15",
                "Luzern");

        return new Journey(List.of(l1, l2, l3, l4, l5));
    }

    @Test
    void journeyIcalConverterToIcalendarWorks() {
        var dateFmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        var vcalendarContext = List.of("VCALENDAR");
        var veventContext = List.of("VCALENDAR", "VEVENT");

        var actual = JourneyIcalConverter.toIcalendar(exampleJourney());
        var unfoldedActual = actual.replaceAll("\r\n ", "");
        var context = new ArrayList<String>();
        var requiredNames = new HashSet<>(
                Set.of("VERSION", "PRODID", "UID", "DTSTAMP", "DTSTART", "SUMMARY", "DESCRIPTION"));

        for (var line : unfoldedActual.split("\r\n")) {
            var colonLoc = line.indexOf(':');
            var name = line.substring(0, colonLoc);
            var value = line.substring(colonLoc + 1);
            requiredNames.remove(name);
            switch (name) {
                case "BEGIN" ->
                        context.addLast(value);
                case "END" -> {
                    assertFalse(context.isEmpty());
                    context.removeLast();
                }
                case "VERSION" -> {
                    assertEquals("2.0", value);
                    assertEquals(vcalendarContext, context);
                }
                case "PRODID" -> {
                    assertEquals("ReCHor", value);
                    assertEquals(vcalendarContext, context);
                }
                case "UID" -> {
                    assertFalse(value.isBlank());
                    assertEquals(veventContext, context);
                }
                case "DTSTAMP" -> {
                    var timeStamp = LocalDateTime.parse(value, dateFmt);
                    var elapsed = Duration.between(timeStamp, LocalDateTime.now()).abs();
                    assertTrue(elapsed.compareTo(Duration.ofSeconds(10)) < 0);
                    assertEquals(veventContext, context);
                }
                case "DTSTART" -> {
                    var timeStart = LocalDateTime.parse(value, dateFmt);
                    assertEquals(exampleJourney().depTime(), timeStart);
                    assertEquals(veventContext, context);
                }
                case "DTEND" -> {
                    var timeEnd = LocalDateTime.parse(value, dateFmt);
                    assertEquals(exampleJourney().arrTime(), timeEnd);
                    assertEquals(veventContext, context);
                }
                case "SUMMARY" -> {
                    assertEquals("Ecublens VD, EPFL → Romont FR", value);
                    assertEquals(veventContext, context);
                }
                case "DESCRIPTION" -> {
                    assertEquals(
                            "16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\n" +
                            "trajet à pied (3 min)\\n" +
                            "16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\n" +
                            "changement (5 min)\\n" +
                            "16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)", value);
                    assertEquals(veventContext, context);
                }
            }
        }
        assertEquals(Set.of(), requiredNames);
    }

    @Nested
    class JourneyExtractorTest {
        static Path testPath(String path) {
            var maybeTestDataDir = System.getenv("RECHOR_TEST_DATA_DIR");
            return maybeTestDataDir != null
                    ? Path.of(maybeTestDataDir).resolve(path)
                    : Path.of(path);
        }

        private static Profile readProfile() throws IOException {
            var timeTable = FileTimeTable.in(testPath("timetable"));
            var date = LocalDate.of(2025, Month.MARCH, 18);
            var arrStationId = stationId(timeTable, "Gruyères");

            var path = testPath("profile_" + date + "_" + arrStationId + ".txt");
            try (BufferedReader r = Files.newBufferedReader(path)) {
                var profileB = new Profile.Builder(timeTable, date, arrStationId);
                var stationId = -1;
                var line = (String) null;
                while ((line = r.readLine()) != null) {
                    stationId += 1;
                    if (line.isEmpty()) continue;
                    var frontB = new ParetoFront.Builder();
                    for (var t : line.split(","))
                        frontB.add(Long.parseLong(t, 16));
                    profileB.setForStation(stationId, frontB);
                }
                return profileB.build();
            }
        }

        private static Profile readProfileUnchecked() {
            try {
                return readProfile();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private static int stationId(TimeTable timeTable, String name) {
            var stations = timeTable.stations();
            for (var i = 0; i < stations.size(); i += 1)
                if (stations.name(i).equals(name)) return i;
            throw new NoSuchElementException();
        }

        private static final Profile PROFILE = readProfileUnchecked();

        @Test
        void journeyExtractorJourneysWorksWithSingleTransportLeg() {
            var timeTable = PROFILE.timeTable();
            var depStationId = stationId(timeTable, "Le Pâquier-Montbarry");
            var journeys = JourneyExtractor.journeys(PROFILE, depStationId);
            assertEquals(39, journeys.size());
            for (var journey : journeys) {
                assertEquals(1, journey.legs().size());
                assertInstanceOf(Journey.Leg.Transport.class, journey.legs().getFirst());
            }
        }

        @Test
        void journeyExtractorJourneyWorksWithInitialFootLeg() {
            var timeTable = PROFILE.timeTable();
            var depStationId = stationId(timeTable, "Le Pâquier-Montbarry, gare");
            var journeys = JourneyExtractor.journeys(PROFILE, depStationId);
            assertEquals(39, journeys.size());
            for (var journey : journeys) {
                assertEquals(2, journey.legs().size());
                assertInstanceOf(Journey.Leg.Foot.class, journey.legs().getFirst());
                assertInstanceOf(Journey.Leg.Transport.class, journey.legs().getLast());
            }
        }

        @Test
        void journeyExtractorJourneyWorksWithFinalFootLeg() {
            var timeTable = PROFILE.timeTable();
            var depStationId = stationId(timeTable, "Pringy, village");
            var journeys = JourneyExtractor.journeys(PROFILE, depStationId);
            assertEquals(20, journeys.size());
            for (var journey : journeys) {
                assertEquals(2, journey.legs().size());
                assertInstanceOf(Journey.Leg.Transport.class, journey.legs().getFirst());
                assertInstanceOf(Journey.Leg.Foot.class, journey.legs().getLast());
            }
        }

        @Test
        void journeyExtractorJourneyWorksWithComplexJourney() {
            var timeTable = PROFILE.timeTable();
            var d = PROFILE.date();
            var depStationId = stationId(timeTable, "Martina, cunfin");
            var journeys = JourneyExtractor.journeys(PROFILE, depStationId);
            assertEquals(22, journeys.size());

            var j = journeys.get(6);
            assertEquals(13, j.legs().size());

            if (j.legs().get(4) instanceof Journey.Leg.Transport t) {
                assertEquals("Klosters Platz", t.depStop().name());
                assertEquals("2", t.depStop().platformName());
                assertEquals(46.869210, t.depStop().latitude(), 1e-6);
                assertEquals(9.880940, t.depStop().longitude(), 1e-6);

                assertEquals("Landquart", t.arrStop().name());
                assertEquals("6", t.arrStop().platformName());
                assertEquals(46.967440, t.arrStop().latitude(), 1e-6);
                assertEquals(9.554045, t.arrStop().longitude(), 1e-6);

                var sIt = t.intermediateStops().iterator();
                var s = sIt.next();
                assertEquals(d.atTime(10, 33), s.arrTime());
                assertEquals(d.atTime(10, 33), s.depTime());
                assertEquals("Klosters Dorf", s.stop().name());

                s = sIt.next();
                assertEquals(d.atTime(10, 47), s.arrTime());
                assertEquals(d.atTime(10, 48), s.depTime());
                assertEquals("Küblis", s.stop().name());

                s = sIt.next();
                assertEquals(d.atTime(10, 54), s.arrTime());
                assertEquals(d.atTime(10, 54), s.depTime());
                assertEquals("Jenaz", s.stop().name());

                s = sIt.next();
                assertEquals(d.atTime(10, 59), s.arrTime());
                assertEquals(d.atTime(11, 0), s.depTime());
                assertEquals("Schiers", s.stop().name());

                assertFalse(sIt.hasNext());
            } else fail();

            if (j.legs().get(5) instanceof Journey.Leg.Foot f) {
                assertEquals(d.atTime(11, 10), f.depTime());
                assertEquals(d.atTime(11, 14), f.arrTime());

                assertTrue(f.isTransfer());
            } else fail();
        }
    }
}