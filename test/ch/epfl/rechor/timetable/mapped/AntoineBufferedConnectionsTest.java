package ch.epfl.rechor.timetable.mapped;


import ch.epfl.rechor.Bits32_24_8;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Antoine Heurtier (393038)
 */
public class AntoineBufferedConnectionsTest {

    private final HexFormat hex = HexFormat.ofDelimiter(" ");
    private final byte[] bytes = hex.parseHex(
            "ED 9B E7 8C A5 87 CB D8 3D C1 59 06 "+
            "FC 57 83 AB 61 73 83 A7 7F 3C 6E 5A " +
            "54 06 3E AA A7 89 10 F2 CB 18 6E BC " +
            "11 68 0C 84 6A 78 58 EC 7C 68 DF 7D");
    private final ByteBuffer buffer = ByteBuffer.wrap(bytes);

    private final byte[] succBytes = hex.parseHex("3D C1 59 07 " +
            "7F 3C 6E 5B " +
            "CB 18 6E BD " +
            "7C 68 DF 7E");
    private final ByteBuffer succBuffer = ByteBuffer.wrap(succBytes);

    private final BufferedConnections bufferedConnections = new BufferedConnections(buffer, succBuffer);

    private final ByteBuffer emptyBuffer = ByteBuffer.wrap(HexFormat.ofDelimiter("").parseHex(""));
    private final ByteBuffer emptySuccBuffer = ByteBuffer.wrap(HexFormat.ofDelimiter("").parseHex(""));

    private final BufferedConnections emptyBufferedConnections = new BufferedConnections(emptyBuffer, emptySuccBuffer);


    @Test
    public void depStopIdWorksOnNonTrivialBuffer(){
        assertEquals(0xED9B, bufferedConnections.depStopId(0));
        assertEquals(0xFC57, bufferedConnections.depStopId(1));
        assertEquals(0x5406, bufferedConnections.depStopId(2));
        assertEquals(0x1168, bufferedConnections.depStopId(3));
    }

    @Test
    public void depStopIdWorksOnEmptyBuffer(){
        assertThrows(IndexOutOfBoundsException.class, () -> emptyBufferedConnections.depStopId(0));
    }

    @Test
    public void depMinsWorksOnNonTrivialBuffer(){
        assertEquals(0xE78C, bufferedConnections.depMins(0));
        assertEquals(0x83AB, bufferedConnections.depMins(1));
        assertEquals(0x3EAA, bufferedConnections.depMins(2));
        assertEquals(0x0C84, bufferedConnections.depMins(3));
    }

    @Test
    public void depMinsWorksOnEmptyBuffer(){
        assertThrows(IndexOutOfBoundsException.class, () -> emptyBufferedConnections.depMins(0));
    }

    @Test
    public void arrStopIdWorksOnNonTrivialBuffer(){
        assertEquals(0xA587, bufferedConnections.arrStopId(0));
        assertEquals(0x6173, bufferedConnections.arrStopId(1));
        assertEquals(0xA789, bufferedConnections.arrStopId(2));
        assertEquals(0x6A78, bufferedConnections.arrStopId(3));
    }

    @Test
    public void arrStopIdWorksOnEmptyBuffer(){
        assertThrows(IndexOutOfBoundsException.class, () -> emptyBufferedConnections.arrStopId(0));
    }

    @Test
    public void arrMinsWorksOnNonTrivialBuffer(){
        assertEquals(0xCBD8, bufferedConnections.arrMins(0));
        assertEquals(0x83A7, bufferedConnections.arrMins(1));
        assertEquals(0x10F2, bufferedConnections.arrMins(2));
        assertEquals(0x58EC, bufferedConnections.arrMins(3));
    }

    @Test
    public void arrMinsWorksOnEmptyBuffer(){
        assertThrows(IndexOutOfBoundsException.class, () -> emptyBufferedConnections.arrMins(0));
    }

    @Test
    public void tripIdWorksOnNonTrivialBuffer(){
        assertEquals(Bits32_24_8.unpack24(0x3DC15906), bufferedConnections.tripId(0));
        assertEquals(Bits32_24_8.unpack24(0x7F3C6E5A), bufferedConnections.tripId(1));
        assertEquals(Bits32_24_8.unpack24(0xCB186EBC), bufferedConnections.tripId(2));
        assertEquals(Bits32_24_8.unpack24(0x7C68DF7D), bufferedConnections.tripId(3));
    }

    @Test
    public void tripIdWorksOnEmptyBuffer(){
        assertThrows(IndexOutOfBoundsException.class, () -> emptyBufferedConnections.tripId(0));
    }

    @Test
    public void tripPosWorksOnNonTrivialBuffer(){
        assertEquals(Bits32_24_8.unpack8(0x3DC15906), bufferedConnections.tripPos(0));
        assertEquals(Bits32_24_8.unpack8(0x7F3C6E5A), bufferedConnections.tripPos(1));
        assertEquals(Bits32_24_8.unpack8(0xCB186EBC), bufferedConnections.tripPos(2));
        assertEquals(Bits32_24_8.unpack8(0x7C68DF7D), bufferedConnections.tripPos(3));
    }

    @Test
    public void tripPosWorksOnEmptyBuffer(){
        assertThrows(IndexOutOfBoundsException.class, () -> emptyBufferedConnections.tripPos(0));
    }

    @Test
    public void sizeWorksOnNonTrivialBuffer(){
        assertEquals(4, bufferedConnections.size());
    }

    @Test
    public void nextConnectionIdWorksOnNonTrivialBuffer(){
        assertEquals(0x3DC15907, bufferedConnections.nextConnectionId(0));
        assertEquals(0x7F3C6E5B, bufferedConnections.nextConnectionId(1));
        assertEquals(0xCB186EBD, bufferedConnections.nextConnectionId(2));
        assertEquals(0x7C68DF7E, bufferedConnections.nextConnectionId(3));
    }

    @Test
    public void nextConnectionIdWorksOnTrivialBuffer(){
        assertThrows(IndexOutOfBoundsException.class, () -> emptyBufferedConnections.nextConnectionId(0));
    }

    @Test
    public void sizeWorksOnEmptyBuffer(){
        assertEquals(0, emptyBufferedConnections.size());
    }
}
