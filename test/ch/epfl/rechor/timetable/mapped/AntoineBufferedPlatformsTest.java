package ch.epfl.rechor.timetable.mapped;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Antoine Heurtier (393038)
 */
public class AntoineBufferedPlatformsTest {

    @Test
    public void bufferedPlatformsWorksWithPDFExample(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] platformsBytes = hexFormat.parseHex("00 00 00 00 00 01 00 00 00 00 00 01");

        ByteBuffer byteBuffer = ByteBuffer.wrap(platformsBytes);

        ArrayList<String> stringTable = new ArrayList<>();
        stringTable.add("1");
        stringTable.add("70");
        stringTable.add("Anet");
        stringTable.add("Ins");
        stringTable.add("Lausanne");
        stringTable.add("Losanna");
        stringTable.add("Palézieux");

        BufferedPlatforms bufferedPlatforms = new BufferedPlatforms(stringTable, byteBuffer);

        assertEquals("1", bufferedPlatforms.name(0));
        assertEquals("70", bufferedPlatforms.name(1));
        assertEquals("1", bufferedPlatforms.name(2));

        assertEquals(0, bufferedPlatforms.stationId(0));
        assertEquals(0, bufferedPlatforms.stationId(1));
        assertEquals(1, bufferedPlatforms.stationId(2));

        assertEquals(3 , bufferedPlatforms.size());

        assertThrows(IndexOutOfBoundsException.class, () -> {
            bufferedPlatforms.name(3);
        });

        assertThrows(IndexOutOfBoundsException.class, () -> {
            bufferedPlatforms.stationId(3);
        });
    }

    private BufferedPlatforms platforms;
    private List<String> stringTable;

    @BeforeEach
    void setupPlatforms() {
        String hexPlatforms = "00 00 00 01 " + "00 01 00 00";
        byte[] platformsData = HexFormat.ofDelimiter(" ").parseHex(hexPlatforms);
        ByteBuffer platformBuffer = ByteBuffer.wrap(platformsData);
        // Create a dummy string table for platform names.
        // Let's assume index 0 corresponds to "1" and index 1 corresponds to "70".
        stringTable = List.of("1", "70");
        platforms = new BufferedPlatforms(stringTable, platformBuffer);
    }

    @Test
    void testBufferedPlatformsName() {
        // For element 0, NAME_ID is 0, so name should be stringTable.get(0) i.e. "1".
        assertEquals("1", platforms.name(0), "Element 0 should have name '1'.");
        // For element 1, NAME_ID is 1, so name should be "70".
        assertEquals("70", platforms.name(1), "Element 1 should have name '70'.");
    }

    @Test
    void testBufferedPlatformsStationId() {
        // For element 0, STATION_ID is 0x0001, so should return 1.
        assertEquals(1, platforms.stationId(0), "Element 0 station ID should be 1.");
        // For element 1, STATION_ID is 0x0000, so should return 0.
        assertEquals(0, platforms.stationId(1), "Element 1 station ID should be 0.");
    }

    @Test
    void testBufferedPlatformsOutOfBounds() {
        // Accessing a platform with invalid index should throw exception.
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.name(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.name(2));
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.stationId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.stationId(2));
    }


}
