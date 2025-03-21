package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Class MyBufferedTripsTest
 *
 * @author Damien de Ryck (371959)
 * @author Alexandre Alalouf (378943)
 */
public class DamienBufferedTripsTest {

    private HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    private byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03");
    private ByteBuffer buffer = ByteBuffer.wrap(bytes);
    private List<String> strings = new ArrayList<>();
    private BufferedTrips bufferedTrips;

    @Test
    void routeIdWorksOnNonTrivialBuffer(){
        bufferedTrips = new BufferedTrips(strings,buffer);
        assertEquals(0x0005, bufferedTrips.routeId(0));
    }

    @Test
    void routeIdWorksOnTrivialBuffer(){
        byte[] bytes = hexFormat.parseHex("");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        bufferedTrips = new BufferedTrips(strings,buffer);
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedTrips.routeId(0));
    }

    @Test
    void destinationWorksOnNonTrivialBuffer(){
        strings.add("1");
        strings.add("70");
        strings.add("Anet");
        strings.add("Ins");
        strings.add("Lausanne");
        strings.add("Losanna");
        strings.add("Palézieux");
        bufferedTrips = new BufferedTrips(strings,buffer);
        assertEquals("Lausanne", bufferedTrips.destination(0));
    }

    @Test
    void destinationWorksOnTrivialBuffer(){
        byte[] bytes = hexFormat.parseHex("");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        bufferedTrips = new BufferedTrips(strings,buffer);
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedTrips.destination(0));
    }

    @Test
    void sizeWorksOnNonTrivialBuffer(){
        bufferedTrips = new BufferedTrips(strings,buffer);
        assertEquals(2, bufferedTrips.size());
    }

    @Test
    void sizeWorksOnTrivialBuffer(){
        byte[] bytes = hexFormat.parseHex("");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        bufferedTrips = new BufferedTrips(strings,buffer);
        assertEquals(0, bufferedTrips.size());
    }
}
