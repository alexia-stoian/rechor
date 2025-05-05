package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Provides access to a table of stations represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class BufferedStations implements Stations {
    private static final double scalb = Math.scalb(360d, -32);
    private static final int STATION_NAME_ID = 0;
    private static final int LONGITUDE = 1;
    private static final int LATITUDE = 2;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    Structure.Field field0 =
            new Structure.Field(STATION_NAME_ID, Structure.FieldType.U16);
    Structure.Field field1 =
            new Structure.Field(LONGITUDE, Structure.FieldType.S32);
    Structure.Field field2 =
            new Structure.Field(LATITUDE, Structure.FieldType.S32);
    Structure structure = new Structure(field0, field1, field2);


    /**
     * Constructs an instance providing access to the flattened data
     * available in the array buffer, using the string table stringTable
     * to determine the value of the strings referenced by that data
     *
     * @param stringTable the given string table
     * @param buffer      the given buffer
     */
    public BufferedStations(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(structure, buffer);
    }

    /**
     * Returns the name of the station with the given index
     *
     * @param id the given index
     * @return the name of the station with the given index
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(STATION_NAME_ID, id));
    }

    /**
     * Returns the longitude, in degrees, of the station with the given index.
     *
     * @param id the given index
     * @return the longitude, in degrees, of the station with the given index
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public double longitude(int id) {
        return (buffer.getS32(LONGITUDE, id)) * scalb;
    }

    /**
     * Returns the latitude, in degrees, of the station with the given index.
     *
     * @param id the given index
     * @return the latitude, in degrees, of the station with the given index
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public double latitude(int id) {
        return (buffer.getS32(LATITUDE, id)) * scalb;
    }

    /**
     * Returns the number of elements the array contains
     */
    @Override
    public int size() {
        return buffer.size();
    }
}
