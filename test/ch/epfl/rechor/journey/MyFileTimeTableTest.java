package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.LocalDate;


import static org.junit.jupiter.api.Assertions.*;

class MyFileTimeTableTest {

    @Test
    void LoadsDataCorrectly() throws IOException {
        Path testDir = Path.of("timetable");
        TimeTable tt = FileTimeTable.in(testDir);

        assertNotNull(tt);

        // All should load
        assertNotNull(tt.stations());
        assertNotNull(tt.stationAliases());
        assertNotNull(tt.platforms());
        assertNotNull(tt.routes());
        assertNotNull(tt.transfers());
    }

    @Test
    void connectionsForLoadsCorrectlyWhenFilesExist() {
        try {
            Path testDir = Path.of("timetable");
            TimeTable tt = FileTimeTable.in(testDir);

            LocalDate testDate = LocalDate.of(2025, 3, 22);
            Connections connections = tt.connectionsFor(testDate);

            assertNotNull(connections); // Connections should be successfully loaded
        } catch (IOException e) {
            // Wrap checked exception to keep test clean
            throw new RuntimeException(e);
        }
    }

    //tripsFor returns non-empty Trips when the file exists
    @Test
    void tripsForLoadsCorrectlyWhenFilesExist() throws IOException {
        Path testDir = Path.of("timetable");
        TimeTable tt = FileTimeTable.in(testDir);
        for(int i =17; i<=30; i++) {
            LocalDate testDate = LocalDate.of(2025, 3, i);
            Trips trips = tt.tripsFor(testDate);

            assertNotNull(trips);
            assertTrue(trips.size() > 0, "Trips should not be empty");
        }
    }
    //connectionsFor returns non-empty Trips when the file exists
    @Test
    void ConnectionsForLoadsCorrectlyWhenFilesExist() throws IOException {
        Path testDir = Path.of("timetable");
        TimeTable tt = FileTimeTable.in(testDir);
        for(int i =17; i<=23; i++) {
            LocalDate testDate = LocalDate.of(2025, 3, i);
            Connections connections = tt.connectionsFor(testDate);
            assertNotNull(connections);
            assertTrue(connections.size() > 0, "Connections should not be empty");
        }
    }
    /**
     * Verifies that if a date directory is missing, tripsFor throws an UncheckedIOException.
     */
    @Test
    void tripsForThrowsWhenDateDirectoryMissing() throws IOException {
        Path testDir = Path.of("timetable");
        TimeTable tt = FileTimeTable.in(testDir);

        // Non existent date
        LocalDate nonExistentDate = LocalDate.of(3000, 1, 1);
        assertThrows(UncheckedIOException.class, () -> tt.tripsFor(nonExistentDate));
    }

    @Test //connectionsFor throws UncheckedIOException when missing
    void connectionsForThrowsWhenDateDirectoryMissing() throws IOException {
        Path testDir = Path.of("timetable");
        TimeTable tt = FileTimeTable.in(testDir);

        LocalDate nonExistentDate = LocalDate.of(3000, 1, 1);
        assertThrows(UncheckedIOException.class, () -> tt.connectionsFor(nonExistentDate));
    }
    @Test
    void fileTimeTableAccessorsWorkAsExpected() throws IOException {
        Path testDir = Path.of("timetable");
        FileTimeTable tt = (FileTimeTable) FileTimeTable.in(testDir);

        assertEquals(testDir, tt.directory());
        assertNotNull(tt.stringTable());
        assertFalse(tt.stringTable().isEmpty());
    }
}