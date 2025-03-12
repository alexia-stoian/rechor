package ch.epfl.rechor.timetable;

import static org.junit.jupiter.api.Assertions.*;

import ch.epfl.rechor.timetable.mapped.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;

class TimetableMappedTests {

    @Test
    void testStructure() {
        Structure structure = new Structure(
                Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.S32)
        );
        assertEquals(6, structure.totalSize());
        assertEquals(2, structure.offset(1, 0));
        assertEquals(8, structure.offset(1, 1));
    }

    @Test
    void testStructuredBuffer() {
        Structure structure = new Structure(
                Structure.field(0, Structure.FieldType.U8),
                Structure.field(1, Structure.FieldType.U16),
                Structure.field(2, Structure.FieldType.S32)
        );
        byte[] data = new byte[]{0x01, 0x00, 0x02, 0x00, 0x00, 0x00, 0x03};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        StructuredBuffer structuredBuffer = new StructuredBuffer(structure, buffer);
        assertEquals(1, structuredBuffer.getU8(0, 0));
        assertEquals(2, structuredBuffer.getU16(1, 0));
        assertEquals(3, structuredBuffer.getS32(2, 0));
    }

    @Test
    void testBufferedStations() {
        List<String> stringTable = List.of("1","70","Anet","Ins","Lausanne","Losanna", "Palézieux");
        byte[] data = new byte[]{0x00, 0x04, 0x04, (byte) 0xB6, (byte) 0xCA, 0x14, 0x21, 0x14, 0x1F, (byte) 0xA1,0x00,0x06,0x04,(byte)0xDC,(byte)0xCC,0x12,0x21,0x18,(byte) 0xDA, 0x03};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        BufferedStations stations = new BufferedStations(stringTable, buffer);
        assertEquals("Lausanne", stations.name(0));
        assertEquals("Palézieux",stations.name(1));
       assertEquals(6.629092, stations.longitude(0),1e6);
        assertEquals(46.516792, stations.latitude(0),1e6);
    }

    @Test
    void testBufferedStationAliases() {
        List<String> stringTable = List.of("1","70","Anet","Ins","Lausanne","Losanna", "Palézieux");
        byte[] data = new byte[]{0x00, 0x05, 0x00, 0x04, 0x00, 0x02,0x00,0x03};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        BufferedStationAliases aliases = new BufferedStationAliases(stringTable, buffer);
        assertEquals("Losanna", aliases.alias(0));
        assertEquals("Lausanne", aliases.stationName(0));
        assertEquals("Anet", aliases.alias(1));
        assertEquals("Ins", aliases.stationName(1));
    }

    @Test
    void testBufferedPlatforms() {
        List<String> stringTable = List.of("1","70","Anet","Ins","Lausanne","Losanna", "Palézieux");
        byte[] data = new byte[]{0x00, 0x00, 0x00,0x00,0x00, 0x01, 0x00, 0x00, 0x00,0x00,0x00, 0x01};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        BufferedPlatforms platforms = new BufferedPlatforms(stringTable, buffer);
        assertEquals("1", platforms.name(0));
        assertEquals("70", platforms.name(1));
        assertEquals("1", platforms.name(2));
    }
    private Structure structure;
    private StructuredBuffer buffer;
    private ByteBuffer byteBuffer;

    @BeforeEach
    void setUp() {
        structure = new Structure(
                Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.S32)
        );
        byteBuffer = ByteBuffer.allocate(12);
        byteBuffer.putShort((short) 1); // U16
        byteBuffer.putInt(100000); // S32
        byteBuffer.putShort((short) 2);
        byteBuffer.putInt(-50000);
        byteBuffer.rewind();
        buffer = new StructuredBuffer(structure, byteBuffer);
    }

    @Test
    void testStructureTotalSize() {
        assertEquals(6, structure.totalSize());
    }

    @Test
    void testOffsetCalculation() {
        assertEquals(0, structure.offset(0, 0)); // First field first element
        assertEquals(2, structure.offset(1, 0)); // Second field first element
        assertEquals(6, structure.offset(0, 1)); // First field second element
        assertEquals(8, structure.offset(1, 1)); // Second field second element
    }

    @Test
    void testBufferSize() {
        assertEquals(2, buffer.size());
    }

    @Test
    void testGetU16() {
        assertEquals(1, buffer.getU16(0, 0));
        assertEquals(2, buffer.getU16(0, 1));
    }

    @Test
    void testGetS32() {
        assertEquals(100000, buffer.getS32(1, 0));
        assertEquals(-50000, buffer.getS32(1, 1));
    }

    @Test
    void testInvalidFieldIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(2, 0));
    }

    @Test
    void testInvalidElementIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getS32(1, 2));
    }

    @Test
    void testBufferedStations1() {
        List<String> stringTable = Arrays.asList("Lausanne", "Geneva");
        byte[] stationData = {0x01, 0x00, 0x00, 0x00, 0x06, 0x2A, (byte) 0xCA, 0x14, 0x21, 0x14, 0x1F, (byte) 0xA1};
        ByteBuffer stationBuffer = ByteBuffer.wrap(stationData);
        BufferedStations stations = new BufferedStations(stringTable, stationBuffer);
        assertEquals("Lausanne", stations.name(0));
    }

    @Test
    void testBufferedStationAliases1() {
        List<String> stringTable = Arrays.asList("", "Lausanne", "Losanna", "Geneva", "Genève");
        byte[] aliasData = {0x02, 0x00, 0x01, 0x00, 0x03, 0x00, 0x04, 0x00};
        ByteBuffer aliasBuffer = ByteBuffer.wrap(aliasData);
        BufferedStationAliases aliases = new BufferedStationAliases(stringTable, aliasBuffer);
    }

    @Test
    void testBufferedPlatforms1() {
        List<String> stringTable = Arrays.asList("", "1", "2", "3", "Lausanne", "Geneva");
        byte[] platformData = {0x01, 0x00, 0x04, 0x00, 0x02, 0x00, 0x04, 0x00, 0x03, 0x00, 0x05, 0x00};
        ByteBuffer platformBuffer = ByteBuffer.wrap(platformData);
        BufferedPlatforms platforms = new BufferedPlatforms(stringTable, platformBuffer);
//        assertEquals("Lausanne", platforms.name(0));
       // assertEquals("3", platforms.name(2));
    //    assertEquals("Geneva", platforms.name(2));
    }
}
