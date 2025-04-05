package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.StationAliases;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Provides access to a table of alternative station names represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class BufferedStationAliases implements StationAliases {
    private static final int ALIAS_ID = 0;
    private static final int STATION_NAME_ID = 1;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    Structure.Field field0 =
            new Structure.Field(ALIAS_ID, Structure.FieldType.U16);
    Structure.Field field1 =
            new Structure.Field(STATION_NAME_ID, Structure.FieldType.U16);
    Structure structure = new Structure(field0, field1);


    /**
     * Constructs an instance providing access to the flattened data available in the
     * buffer array, using the string table stringTable to determine the value of the
     * strings referenced by that data.
     *
     * @param stringTable the given string table
     * @param buffer      the given buffer
     */
    public BufferedStationAliases(List<String> stringTable, ByteBuffer buffer) {
        this.buffer = new StructuredBuffer(structure, buffer);
        this.stringTable = stringTable;
    }

    /**
     * Returns the given alternative index name.
     *
     * @param id the given index
     * @return the given alternative index name
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public String alias(int id) {
        return stringTable.get(buffer.getU16(ALIAS_ID, id));
    }

    /**
     * Returns the name of the station to which the given index
     * alternative name corresponds.
     *
     * @param id the given index
     * @return the name of the station to which the given index
     * alternative name corresponds
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public String stationName(int id) {
        return stringTable.get(buffer.getU16(STATION_NAME_ID, id));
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
