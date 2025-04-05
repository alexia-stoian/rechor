package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import ch.epfl.rechor.timetable.Routes;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Provides access to a table of routes represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class BufferedRoutes implements Routes {
    private static final int KIND = 1;
    private final int NAME_ID = 0;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    Structure.Field field0 =
            new Structure.Field(NAME_ID, Structure.FieldType.U16);
    Structure.Field field1 =
            new Structure.Field(KIND, Structure.FieldType.U8);
    Structure structure = new Structure(field0, field1);


    /**
     * Constructs an instance providing access to the flattened data available in the
     * buffer array, using the string table stringTable to determine the value of the
     * strings referenced by that data.
     *
     * @param stringTable the given string table
     * @param buffer      the given buffer
     */
    public BufferedRoutes(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(structure, buffer);
    }

    /**
     * Returns the type of vehicle serving the given index line
     *
     * @param id the given index
     * @return the type of vehicle serving the given index line
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public Vehicle vehicle(int id) {
        Vehicle[] vehicles = Vehicle.values();
        return vehicles[buffer.getU8(KIND, id)];
    }

    /**
     * Returns the name of the given index line
     *
     * @param id the given index
     * @return the name of the given index line
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(NAME_ID, id));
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
