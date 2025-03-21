package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class StefanBufferedStationAliasesTest {
    ArrayList<String> stringTable = new ArrayList<>();

    @Test
    void alias() {
        stringTable.add("1");
        stringTable.add("70");
        stringTable.add("Anet");
        stringTable.add("Ins");
        stringTable.add("Lausanne");
        stringTable.add("Losanna");
        stringTable.add("Palézieux");
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] namesAndAliases = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(namesAndAliases);
        BufferedStationAliases bufferedData = new BufferedStationAliases(stringTable, byteBuffer);
        assertEquals("Losanna", bufferedData.alias(0));
        assertEquals("Anet", bufferedData.alias(1));

    }

    @Test
    void stationName() {
        stringTable.add("1");
        stringTable.add("70");
        stringTable.add("Anet");
        stringTable.add("Ins");
        stringTable.add("Lausanne");
        stringTable.add("Losanna");
        stringTable.add("Palézieux");
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] namesAndAliases = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(namesAndAliases);
        BufferedStationAliases bufferedData = new BufferedStationAliases(stringTable, byteBuffer);
        assertEquals("Lausanne", bufferedData.stationName(0));
        assertEquals("Ins", bufferedData.stationName(1));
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
        byte[] namesAndAliases = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(namesAndAliases);
        BufferedStationAliases bufferedData = new BufferedStationAliases(stringTable, byteBuffer);
        assertEquals(2, bufferedData.size());
    }
}