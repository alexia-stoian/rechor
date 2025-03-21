package ch.epfl.rechor.timetable.mapped;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
public class AnaBufferedTrips2 {



        private List<String> stringTable;
        private BufferedTrips trips;

        @BeforeEach
        void setUp() {
            // Reuse a string table similar to routes (route names and destination names)
            stringTable = Arrays.asList(
                    "RouteA", "RouteB", "RouteC",
                    "DestinationX", "DestinationY", "DestinationZ", "RouteExtra"
            );
            // Prepare ByteBuffer for 4 trips. Each trip record: [U16 routeId, U16 destinationId].
            // Trip 0: routeId=1, destinationId=3 ("DestinationX")
            // Trip 1: routeId=0, destinationId=4 ("DestinationY")
            // Trip 2: routeId=2, destinationId=5 ("DestinationZ")
            // Trip 3: routeId=3, destinationId=5 ("DestinationZ" again, testing reuse)
            ByteBuffer buffer = ByteBuffer.allocate(4 * 4);
            buffer.putShort((short) 1).putShort((short) 3);
            buffer.putShort((short) 0).putShort((short) 4);
            buffer.putShort((short) 2).putShort((short) 5);
            buffer.putShort((short) 3).putShort((short) 5);
            buffer.flip();
            trips = new BufferedTrips(stringTable, buffer);
        }

        @Test
        public void sizeReturnsNumberOfTrips() {
            assertEquals(4, trips.size(), "size() should return the number of trips (4)");
        }

        @Test
        public void routeAndDestinationReturnCorrectValues() {
            // Validate each trip's route index and destination name
            assertEquals(1, trips.routeId(0), "Trip 0 route() should return 1");
            assertEquals("DestinationX", trips.destination(0), "Trip 0 destination() should be 'DestinationX'");
            assertEquals(0, trips.routeId(1), "Trip 1 route() should return 0");
            assertEquals("DestinationY", trips.destination(1), "Trip 1 destination() should be 'DestinationY'");
            assertEquals(2, trips.routeId(2), "Trip 2 route() should return 2");
            assertEquals("DestinationZ", trips.destination(2), "Trip 2 destination() should be 'DestinationZ'");
            assertEquals(3, trips.routeId(3), "Trip 3 route() should return 3 (highest route index)");
            assertEquals("DestinationZ", trips.destination(3), "Trip 3 destination() should be 'DestinationZ' (reused)");
        }

        @Test
        public void routeAndDestinationInvalidIndicesThrow() {
            // Negative trip index
            assertThrows(IndexOutOfBoundsException.class, () -> trips.routeId(-1),
                    "route(-1) should throw IndexOutOfBoundsException");
            assertThrows(IndexOutOfBoundsException.class, () -> trips.destination(-1),
                    "destination(-1) should throw IndexOutOfBoundsException");
            // Index equal to size (out-of-range)
            int invalidTripId = trips.size();  // 4
            assertThrows(IndexOutOfBoundsException.class, () -> trips.routeId(invalidTripId),
                    "route(size) should throw IndexOutOfBoundsException");
            assertThrows(IndexOutOfBoundsException.class, () -> trips.destination(invalidTripId),
                    "destination(size) should throw IndexOutOfBoundsException");
        }

        @Test
        public void emptyTripTableBehavesCorrectly() {
            // Empty trips data
            List<String> emptyStrings = Arrays.asList();
            ByteBuffer emptyBuffer = ByteBuffer.allocate(0);
            BufferedTrips emptyTrips = new BufferedTrips(emptyStrings, emptyBuffer);
            assertEquals(0, emptyTrips.size(), "size() should be 0 for empty trips data");
            // Calls for any trip index should throw
            assertThrows(IndexOutOfBoundsException.class, () -> emptyTrips.routeId(0),
                    "route(0) on empty data should throw IndexOutOfBoundsException");
            assertThrows(IndexOutOfBoundsException.class, () -> emptyTrips.destination(0),
                    "destination(0) on empty data should throw IndexOutOfBoundsException");
        }
    }
