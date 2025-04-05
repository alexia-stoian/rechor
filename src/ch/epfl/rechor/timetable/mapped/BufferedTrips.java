package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Trips;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Provides access to a trip table represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class BufferedTrips implements Trips {
    private static final int ROUTE_ID = 0;
    private static final int DESTINATION_ID = 1;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    Structure.Field field0 =
            new Structure.Field(ROUTE_ID, Structure.FieldType.U16);
    Structure.Field field1 =
            new Structure.Field(DESTINATION_ID, Structure.FieldType.U16);
    Structure structure = new Structure(field0, field1);

    /**
     * Constructs an instance providing access to the flattened data
     * available in the buffer array, using the string table stringTable
     * to determine the value of the strings referenced by that data.
     *
     * @param stringTable the given string table
     * @param buffer      the given buffer
     */
    public BufferedTrips(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(structure, buffer);
    }

    /**
     * Returns the index of the line to which the given index trip belongs.
     *
     * @param id the given index
     * @return the index of the line to which the given index trip belongs
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int routeId(int id) {
        return buffer.getU16(ROUTE_ID, id);
    }

    /**
     * Returns the name of the final destination of the trip.
     *
     * @param id the given index
     * @return the name of the final destination of the trip
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public String destination(int id) {
        return stringTable.get(buffer.getU16(DESTINATION_ID, id));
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
