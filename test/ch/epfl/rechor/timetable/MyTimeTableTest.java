package ch.epfl.rechor.timetable;

import ch.epfl.rechor.journey.PackedCriteria;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

class MyTimeTableTest {

    @Test
    void testPlatformName() {
        TimeTable myClass = new TimeTable() {
            @Override
            public Stations stations() {
                return new Stations() {
                    @Override
                    public int size() {
                        return 5;
                    }

                    @Override
                    public String name(int index) {
                        return "Station " + index;
                    }

                    @Override
                    public double longitude(int id) {
                        return 0.0; // Dummy implementation for testing
                    }

                    @Override
                    public double latitude(int id) {
                        return 0.0; // Dummy implementation for testing
                    }
                };
            }

            @Override
            public StationAliases stationAliases() {
                return null;
            }

            @Override
            public Platforms platforms() {
                return new Platforms() {
                    @Override
                    public int size() {
                        return 3;
                    }

                    @Override
                    public String name(int index) {
                        return "Platform " + index;
                    }

                    @Override
                    public int stationId(int index) {
                        return index;
                    }
                };
            }

            @Override
            public Routes routes() {
                return null;
            }

            @Override
            public Transfers transfers() {
                return null;
            }

            @Override
            public Trips tripsFor(LocalDate date) {
                return null;
            }

            @Override
            public Connections connectionsFor(LocalDate date) {
                return null;
            }
        };

        assertEquals("Platform 0", myClass.platformName(5));
        assertEquals("Platform 1", myClass.platformName(6));
        assertEquals("Platform 2", myClass.platformName(7));
        assertEquals(1, myClass.stationId(1));
        assertEquals(1, myClass.stationId(6));
        assertNotEquals(1, myClass.stationId(7));
        //assertEquals(true, myClass.isStationId(0));
        //assertEquals(true, myClass.isStationId(4));
        assertNotEquals(true, myClass.isStationId(5));
        //assertEquals(true, myClass.isPlatformId(7));
        //assertEquals(true, myClass.isPlatformId(5));
        //assertNotEquals(true, myClass.isPlatformId(8));
       // assertThrows(IllegalArgumentException.class, () -> myClass.stationId(8) );
       // assertThrows(IllegalArgumentException.class, () -> myClass.platformName(8));
    }
}