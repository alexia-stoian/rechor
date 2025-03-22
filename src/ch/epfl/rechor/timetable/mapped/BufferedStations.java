/**
 * Provides access to a table of stations represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.List;


public final class BufferedStations implements Stations {
    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    private static final int STATION_NAME_ID = 0;
    private static final int LONGITUDE = 1;
    private static final int LATITUDE = 2;
    Structure.Field structure0 = new Structure.Field(STATION_NAME_ID, Structure.FieldType.U16);
    Structure.Field structure1 = new Structure.Field(LONGITUDE, Structure.FieldType.S32);
    Structure.Field structure2 = new Structure.Field(LATITUDE,Structure.FieldType.S32);



    /**
     * Constructs an instance providing access to the flattened data available in the array buffer, using the string
     * table stringTable to determine the value of the strings referenced by that data
     * @param stringTable the given string table
     * @param buffer the given buffer
     */
    public BufferedStations(List<String> stringTable, ByteBuffer buffer)
    {
        this.stringTable=stringTable;
        this.buffer = new StructuredBuffer(new Structure(structure0, structure1, structure2), buffer);
    }

    /**
     * Returns the name of the station with the given index
     * @param id the given index
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(STATION_NAME_ID,id));
    }

    /**
     * Returns the longitude, in degrees, of the station with the given index
     * @param id the given index
     */
    @Override
    public double longitude(int id) {
       return  (buffer.getS32(LONGITUDE,id)) * Math.scalb(360d, -32);
    }

    /**
     * Returns the latitude, in degrees, of the station with the given index.
     * @param id the given index
     * @return the latitude, in degrees, of the station with the given index
     */
    @Override
    public double latitude(int id) {
        return  (buffer.getS32(LATITUDE,id)) * Math.scalb(360d, -32);
    }
    /**
     *Returns the number of elements the array contains
     */
    @Override
    public int size() {

        return buffer.size();
    }
}
