package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TesteAnaBufferedRoutes {
    private BufferedRoutes routes;

    @BeforeEach
    public void setup() {
        // Create a string table for route names.
        // According to the specification, the NAME_ID stored in each route record indexes this list.
        List<String> stringTable = Arrays.asList("Route A", "Route B", "Route C");

        // Each route record occupies 3 bytes:
        // - 2 bytes: NAME_ID (U16)
        // - 1 byte: KIND (U8)
        // We'll create 3 route records.
        ByteBuffer buffer = ByteBuffer.allocate(3 * 3); // 3 records * 3 bytes = 9 bytes.

        // Record 0: NAME_ID = 1 (yielding "Route B"), KIND = 0.
        buffer.putShort((short) 1);
        buffer.put((byte) 0);

        // Record 1: NAME_ID = 0 (yielding "Route A"), KIND = 3.
        buffer.putShort((short) 0);
        buffer.put((byte) 3);

        // Record 2: NAME_ID = 2 (yielding "Route C"), KIND = 6.
        buffer.putShort((short) 2);
        buffer.put((byte) 6);

        buffer.flip();

        // Construct the BufferedRoutes instance using the string table and the flattened data.
        routes = new BufferedRoutes(stringTable, buffer);
    }

    @Test
    public void testSize() {
        assertEquals(3, routes.size(), "Size should be 3");
    }

    @Test
    public void testRouteRecord0() {
        // Record 0 should resolve to "Route B" (from stringTable index 1) with kind 0.
        assertEquals("Route B", routes.name(0), "Record 0 name should be 'Route B'");
       // assertEquals(0, routes.kind(0), "Record 0 kind should be 0");
    }

    @Test
    public void testRouteRecord1() {
        // Record 1 should resolve to "Route A" (from stringTable index 0) with kind 3.
        assertEquals("Route A", routes.name(1), "Record 1 name should be 'Route A'");
       // assertEquals(3, routes.kind(1), "Record 1 kind should be 3");
    }

    @Test
    public void testRouteRecord2() {
        // Record 2 should resolve to "Route C" (from stringTable index 2) with kind 6.
        assertEquals("Route C", routes.name(2), "Record 2 name should be 'Route C'");
      //  assertEquals(6, routes.kind(2), "Record 2 kind should be 6");
    }

    @Test
    public void testInvalidIndices() {
        // Verify that both name() and kind() throw IndexOutOfBoundsException for invalid indices.
        assertThrows(IndexOutOfBoundsException.class, () -> routes.name(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> routes.name(3));
       // assertThrows(IndexOutOfBoundsException.class, () -> routes.kind(-1));
        //assertThrows(IndexOutOfBoundsException.class, () -> routes.kind(3));
    }
}
