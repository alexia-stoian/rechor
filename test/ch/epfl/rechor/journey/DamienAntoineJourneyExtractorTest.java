package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The Class MyJourneyExtractorTest
 *
 * @author Damien de Ryck (371959)
 * @author Alexandre Alalouf (378943)
 */
public class DamienAntoineJourneyExtractorTest {



    Profile readProfile(TimeTable timeTable,
                        LocalDate date,
                        int arrStationId) throws IOException {
        Path path =
                Path.of("profile_" + date + "_" + arrStationId + ".txt");
        try (BufferedReader r = Files.newBufferedReader(path)) {
            Profile.Builder profileB =
                    new Profile.Builder(timeTable, date, arrStationId);
            int stationId = -1;
            String line;
            while ((line = r.readLine()) != null) {
                stationId += 1;
                if (line.isEmpty()) continue;
                ParetoFront.Builder frontB = new ParetoFront.Builder();
                for (String t : line.split(","))
                    frontB.add(Long.parseLong(t, 16));
                profileB.setForStation(stationId, frontB);
            }
            return profileB.build();
        }
    }


    @Test
    void journeysWorksOnNonTrivialInput() throws IOException {

        TimeTable t = FileTimeTable.in(Path.of("timetable"));
        LocalDate date = LocalDate.of(2025, 03, 18);
        Profile p = readProfile(t, date, 11486);
        List<Journey> js = JourneyExtractor.journeys(p, 7872);
        String j = JourneyIcalConverter.toIcalendar(js.get(32));
        String[] lines = j.split("\n");
        String partialJ = String.join("\n", Arrays.copyOfRange(lines, 8, 14));

        System.out.println(j);

        String expected = "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19 )\\ntra\r\n" +
                " jet à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5\r\n" +
                " )\\nchangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 vo\r\n" +
                " ie 2)\\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 \r\n" +
                " voie 2)\\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h5\r\n" +
                " 7 voie 2)\r\n";

        assertEquals(expected.replaceAll("\\s", ""), partialJ.replaceAll("\\s", ""));
    }
}