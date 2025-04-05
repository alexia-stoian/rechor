package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Provides access to a table of tracks or platforms represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class BufferedPlatforms implements Platforms {
    private static final int NAME_ID = 0;
    private static final int STATION_ID = 1;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    Structure.Field field0 =
            new Structure.Field(NAME_ID, Structure.FieldType.U16);
    Structure.Field field1 =
            new Structure.Field(STATION_ID, Structure.FieldType.U16);
    Structure structure = new Structure(field0, field1);

    /**
     * Constructs an instance providing access to the flattened data available in the
     * buffer array, using the string table stringTable to determine the value of the
     * strings referenced by that data.
     *
     * @param stringTable the given string table
     * @param buffer      the given buffer
     */
    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer) {
        this.buffer = new StructuredBuffer(structure, buffer);
        this.stringTable = stringTable;
    }

    /**
     * Returns the name of the track or platform
     *
     * @param id the given index
     * @return the name of the track or platform
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(NAME_ID, id));
    }

    /**
     * Returns the index of the station to which this track or platform belongs.
     *
     * @param id the given index
     * @return the index of the station to which this track or platform belongs
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int stationId(int id) {
        return buffer.getU16(STATION_ID, id);
    }

    /**
     * Returns the size of the data
     *
     * @return the size of the data
     */
    @Override
    public int size() {
        return buffer.size();
    }
}
