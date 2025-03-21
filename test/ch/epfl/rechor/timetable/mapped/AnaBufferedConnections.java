package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
public class AnaBufferedConnections {
    private BufferedConnections connections;

    @BeforeEach
    public void setup() {
        // We create 3 connection records.
        // Each record: 2 bytes DEP_STOP_ID, 2 bytes DEP_MINUTES,
        // 2 bytes ARR_STOP_ID, 2 bytes ARR_MINUTES, 4 bytes TRIP_POS_ID.
        // Total per record = 12 bytes.
        ByteBuffer mainBuffer = ByteBuffer.allocate(3 * 12);

        // For clarity, we simulate two courses:
        // Course 100: connection 0 and 1.
        // Course 200: connection 2.
        // TRIP_POS_ID is now a composite: (tripId << 8) | tripPos.
        // Connection 0: tripId = 100, tripPos = 0 => composite = 100 << 8 = 25600.
        mainBuffer.putShort((short) 0);    // DEP_STOP_ID = 0
        mainBuffer.putShort((short) 600);  // DEP_MINUTES = 600 (10:00)
        mainBuffer.putShort((short) 1);    // ARR_STOP_ID = 1
        mainBuffer.putShort((short) 630);  // ARR_MINUTES = 630 (10:30)
        mainBuffer.putInt(25600);          // TRIP_POS composite for course 100, pos 0

        // Connection 1: tripId = 100, tripPos = 1 => composite = 25600 + 1 = 25601.
        mainBuffer.putShort((short) 1);    // DEP_STOP_ID = 1
        mainBuffer.putShort((short) 550);  // DEP_MINUTES = 550 (9:10)
        mainBuffer.putShort((short) 2);    // ARR_STOP_ID = 2
        mainBuffer.putShort((short) 580);  // ARR_MINUTES = 580 (9:40)
        mainBuffer.putInt(25601);          // TRIP_POS composite for course 100, pos 1

        // Connection 2: tripId = 200, tripPos = 0 => composite = 200 << 8 = 51200.
        mainBuffer.putShort((short) 2);    // DEP_STOP_ID = 2
        mainBuffer.putShort((short) 500);  // DEP_MINUTES = 500 (8:20)
        mainBuffer.putShort((short) 3);    // ARR_STOP_ID = 3
        mainBuffer.putShort((short) 530);  // ARR_MINUTES = 530 (8:50)
        mainBuffer.putInt(51200);          // TRIP_POS composite for course 200, pos 0

        mainBuffer.flip();

        // Create the succBuffer containing next connection indices (one int per connection).
        // For course 100:
        // - Connection 0 -> next is connection 1.
        // - Connection 1 (last in course 100) wraps to connection 0.
        // For course 200 (singleton):
        // - Connection 2's next is itself.
        ByteBuffer succByteBuffer = ByteBuffer.allocate(3 * 4);
        succByteBuffer.putInt(1); // For connection 0
        succByteBuffer.putInt(0); // For connection 1
        succByteBuffer.putInt(2); // For connection 2
        succByteBuffer.flip();

        // Construct the BufferedConnections instance using our test buffers.
        connections = new BufferedConnections(mainBuffer, succByteBuffer);
    }

    @Test
    public void testSize() {
        assertEquals(3, connections.size(), "Size should be 3");
    }

    @Test
    public void testGettersConnection0() {
        // Testing connection 0 data
        assertEquals(0, connections.depStopId(0));
        assertEquals(600, connections.depMins(0));
        assertEquals(1, connections.arrStopId(0));
        assertEquals(630, connections.arrMins(0));
        // Now testing the composite methods:
        // Expected composite 25600 = (100 << 8) | 0
        assertEquals(0, connections.tripPos(0), "Connection 0 trip position should be 0");
        assertEquals(100, connections.tripId(0), "Connection 0 trip id should be 100");
    }

    @Test
    public void testGettersConnection1() {
        // Testing connection 1 data
        assertEquals(1, connections.depStopId(1));
        assertEquals(550, connections.depMins(1));
        assertEquals(2, connections.arrStopId(1));
        assertEquals(580, connections.depMins(1));
        // Expected composite 25601 = (100 << 8) | 1
        assertEquals(1, connections.tripPos(1), "Connection 1 trip position should be 1");
        assertEquals(100, connections.tripId(1), "Connection 1 trip id should be 100");
    }

    @Test
    public void testGettersConnection2() {
        // Testing connection 2 data
        assertEquals(2, connections.depStopId(2));
        assertEquals(500, connections.depMins(2));
        assertEquals(3, connections.arrStopId(2));
        assertEquals(530, connections.depMins(2));
        // Expected composite 51200 = (200 << 8) | 0
        assertEquals(0, connections.tripPos(2), "Connection 2 trip position should be 0");
        assertEquals(200, connections.tripId(2), "Connection 2 trip id should be 200");
    }

    @Test
    public void testNextConnections() {
        // For course 100:
        // Connection 0 -> next should be connection 1.
        // Connection 1 -> next should wrap around to connection 0.
        // For course 200:
        // Connection 2 is alone so its next should be itself.
        assertEquals(1, connections.nextConnectionId(0));
        assertEquals(0, connections.nextConnectionId(1));
        assertEquals(2, connections.nextConnectionId(2));
    }

    @Test
    public void testInvalidIndices() {
        // All getters and next() should throw IndexOutOfBoundsException on invalid index.
        assertThrows(IndexOutOfBoundsException.class, () -> connections.depStopId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.depMins(3));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.arrStopId(3));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.arrMins(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.tripPos(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.tripId(100));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.nextConnectionId(3));
    }
}
