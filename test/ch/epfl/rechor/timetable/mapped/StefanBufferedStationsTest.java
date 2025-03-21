package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class StefanBufferedStationsTest {
    ArrayList<String> stringTable = new ArrayList<>();
    @Test
    void name() {
        stringTable.add("1");
        stringTable.add("70");
        stringTable.add("Anet");
        stringTable.add("Ins");
        stringTable.add("Lausanne");
        stringTable.add("Losanna");
        stringTable.add("Palézieux");
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] namesAndAliases = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(namesAndAliases);
        BufferedStations bufferedData = new BufferedStations(stringTable, byteBuffer);
        assertEquals("Lausanne", bufferedData.name(0));
        assertEquals("Palézieux", bufferedData.name(1));
    }

    @Test
    void longitude() {
        stringTable.add("1");
        stringTable.add("70");
        stringTable.add("Anet");
        stringTable.add("Ins");
        stringTable.add("Lausanne");
        stringTable.add("Losanna");
        stringTable.add("Palézieux");
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] namesAndAliases = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(namesAndAliases);
        BufferedStations bufferedData = new BufferedStations(stringTable, byteBuffer);
        assertEquals(6.629092, bufferedData.longitude(0), 0.000001);
        assertEquals(6.837875, bufferedData.longitude(1), 0.000001);
    }

    @Test
    void latitude() {
        stringTable.add("1");
        stringTable.add("70");
        stringTable.add("Anet");
        stringTable.add("Ins");
        stringTable.add("Lausanne");
        stringTable.add("Losanna");
        stringTable.add("Palézieux");
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] namesAndAliases = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(namesAndAliases);
        BufferedStations bufferedData = new BufferedStations(stringTable, byteBuffer);
        assertEquals(46.516792, bufferedData.latitude(0), 0.000001);
        assertEquals(46.542764, bufferedData.latitude(1), 0.000001);
    }

    @Test
    void size() {
        stringTable.add("1");
        stringTable.add("70");
        stringTable.add("Anet");
        stringTable.add("Ins");
        stringTable.add("Lausanne");
        stringTable.add("Losanna");
        stringTable.add("Palézieux");
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] namesAndAliases = hexFormat.parseHex("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(namesAndAliases);
        BufferedStations bufferedData = new BufferedStations(stringTable, byteBuffer);
        assertEquals(2, bufferedData.size());
    }
}