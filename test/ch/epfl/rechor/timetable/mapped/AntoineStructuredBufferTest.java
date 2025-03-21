package ch.epfl.rechor.timetable.mapped;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.*;
import static ch.epfl.rechor.timetable.mapped.Structure.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Antoine Heurtier (393038)
 */
public class AntoineStructuredBufferTest {

    private Structure structure;
    private StructuredBuffer buffer;

    @Test
    public void structuredBufferWorksOnStationsPDFData(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");

        byte[] stations = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");

        ByteBuffer stationsByteBuffer = ByteBuffer.wrap(stations);

        Structure stationsStructure = new Structure(
                field(0, U16),
                field(1, S32),
                field(2, S32)
        );

        StructuredBuffer structuredBuffer = new StructuredBuffer(stationsStructure, stationsByteBuffer);

        assertEquals(4 ,structuredBuffer.getU16(0, 0));
        assertEquals(79088148, structuredBuffer.getS32(1, 0));
        assertEquals(554966945, structuredBuffer.getS32(2, 0));
        assertEquals(6, structuredBuffer.getU16(0, 1));
        assertEquals(81579026, structuredBuffer.getS32(1, 1));
        assertEquals(555276803, structuredBuffer.getS32(2, 1));
    }



    @BeforeEach
    void setupBuffer() {
        structure = new Structure(
                Structure.field(0, FieldType.U8),
                Structure.field(1, FieldType.U16),
                Structure.field(2, FieldType.S32)
        );
        // Create a hex string for 3 elements (7 bytes each => 21 bytes total).
        String hexData =
                "05 00 10 00 00 00 64 " +   // Element 0
                        "FF 01 00 7F FF FF FF " +   // Element 1 (7F FF FF FF = Integer.MAX_VALUE)
                        "00 00 01 80 00 00 00";      // Element 2 (80 00 00 00 = Integer.MIN_VALUE)

        // Remove extra spaces and parse the hex string using HexFormat
        byte[] data = HexFormat.ofDelimiter(" ").parseHex(hexData);
        ByteBuffer byteBuffer = ByteBuffer.wrap(data);
        buffer = new StructuredBuffer(structure, byteBuffer);
    }


    @Test
    void testStructuredBufferSize() {
        // 21 bytes total, each record is 7 bytes, so we should have 3 records.
        assertEquals(3, buffer.size(), "Buffer should contain 3 elements.");
    }

    @Test
    void testGetU8() {
        assertEquals(5, buffer.getU8(0, 0), "Element 0, U8 should be 5.");
        assertEquals(255, buffer.getU8(0, 1), "Element 1, U8 should be 255.");
        assertEquals(0, buffer.getU8(0, 2), "Element 2, U8 should be 0.");
    }

    @Test
    void testGetU16() {
        assertEquals(16, buffer.getU16(1, 0), "Element 0, U16 should be 16.");
        assertEquals(256, buffer.getU16(1, 1), "Element 1, U16 should be 256.");
        assertEquals(1, buffer.getU16(1, 2), "Element 2, U16 should be 1.");
    }

    @Test
    void testGetS32() {
        assertEquals(100, buffer.getS32(2, 0), "Element 0, S32 should be 100.");
        assertEquals(Integer.MAX_VALUE, buffer.getS32(2, 1), "Element 1, S32 should be MAX_INT.");
        assertEquals(Integer.MIN_VALUE, buffer.getS32(2, 2), "Element 2, S32 should be MIN_INT.");
    }

    @Test
    void testStructuredBufferOutOfBounds() {
        // Attempt to access element index 3 (which is out-of-bounds) should throw exception.
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU8(0, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(1, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getS32(2, 3));
    }



}
