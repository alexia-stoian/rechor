package ch.epfl.rechor.timetable.mapped;


import ch.epfl.rechor.PackedRange;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The class MyBufferedTransfersTest
 *
 * @author Damien de Ryck (371959)
 * @author Alexandre Alalouf (378943)
 */

public class DamienBufferedTransfersTest {

    private HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    private byte[] bytes = hexFormat.parseHex("00 07 00 04 00 02 00 03 7E FA");
    private ByteBuffer buffer = ByteBuffer.wrap(bytes);
    private BufferedTransfers bufferedTransfers = new BufferedTransfers(buffer);

    @Test
    void depStationIdWorksOnNonTrivialBuffer(){
        assertEquals(7, bufferedTransfers.depStationId(0));
    }

    @Test
    void depStationIdWorksOnTrivialBuffer(){
        byte[] bytes = hexFormat.parseHex("");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        bufferedTransfers = new BufferedTransfers(buffer);
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedTransfers.depStationId(-5));
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedTransfers.depStationId(bufferedTransfers.size()));
    }

    @Test
    void minutesWorksOnNonTrivialBuffer(){
        assertEquals(0xFA, bufferedTransfers.minutes(1));
    }

    @Test
    void minutesWorksOnTrivialBuffer(){
        byte[] bytes = hexFormat.parseHex("");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        bufferedTransfers = new BufferedTransfers(buffer);
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedTransfers.minutes(-5));
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedTransfers.minutes(bufferedTransfers.size()));
    }


    @Test
    void arrivingAtWorksOnNonTrivialBuffer(){
        byte[] bytes1 = hexFormat.parseHex("00 07 00 00 00 F1 00 00 01 FA");
        ByteBuffer buffer1 = ByteBuffer.wrap(bytes1);
        BufferedTransfers bufferedTransfers1 = new BufferedTransfers(buffer1);
        assertEquals(PackedRange.pack(0,1), bufferedTransfers1.arrivingAt(0));
    }

    @Test
    void arrivingAtWorksOnTrivialBuffer(){
        byte[] bytes1 = hexFormat.parseHex("");
        ByteBuffer buffer1 = ByteBuffer.wrap(bytes1);
        BufferedTransfers bufferedTransfers1 = new BufferedTransfers(buffer1);
        assertThrows(IndexOutOfBoundsException.class, () -> bufferedTransfers1.arrivingAt(-5));
        assertThrows(IndexOutOfBoundsException.class, () -> bufferedTransfers1.arrivingAt(0));
    }

    @Test
    void minutesBetweenWorksOnNonTrivialBuffer(){
        byte[] bytes1 = hexFormat.parseHex("00 07 00 00 00 F1 00 00 01 FA");
        ByteBuffer buffer1 = ByteBuffer.wrap(bytes1);
        BufferedTransfers bufferedTransfers1 = new BufferedTransfers(buffer1);
        assertEquals(0xFA, bufferedTransfers1.minutesBetween(0xF100, 0x0001));
    }

    @Test
    void minutesBetweenWorksOnTrivialBuffer(){
        byte[] bytes1 = hexFormat.parseHex("");
        ByteBuffer buffer1 = ByteBuffer.wrap(bytes1);
        BufferedTransfers bufferedTransfers1 = new BufferedTransfers(buffer1);
        assertThrows(IndexOutOfBoundsException.class, () -> bufferedTransfers1.minutesBetween(-5, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> bufferedTransfers1.minutesBetween(0, bufferedTransfers1.size()));
    }

    @Test
    void sizeWorksOnNonTrivialBuffer(){
        bufferedTransfers = new BufferedTransfers(buffer);
        assertEquals(2,bufferedTransfers.size());
    }

    @Test
    void sizeWorksOnTrivialBuffer(){
        byte[] bytes = hexFormat.parseHex("");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        bufferedTransfers = new BufferedTransfers(buffer);
        assertEquals(0,bufferedTransfers.size());
    }
}
