package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Connections;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static ch.epfl.rechor.Bits32_24_8.unpack24;
import static ch.epfl.rechor.Bits32_24_8.unpack8;

/**
 * Provides access to a connections table represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class BufferedConnections implements Connections {
    private static final int DEP_STOP_ID = 0;
    private static final int DEP_MINUTES = 1;
    private static final int ARR_STOP_ID = 2;
    private static final int ARR_MINUTES = 3;
    private static final int TRIP_POS_ID = 4;

    private final StructuredBuffer buffer;
    private final IntBuffer succBuffer;
    Structure.Field field0 =
            new Structure.Field(DEP_STOP_ID, Structure.FieldType.U16);
    Structure.Field field1 =
            new Structure.Field(DEP_MINUTES, Structure.FieldType.U16);
    Structure.Field field2 =
            new Structure.Field(ARR_STOP_ID, Structure.FieldType.U16);
    Structure.Field field3 =
            new Structure.Field(ARR_MINUTES, Structure.FieldType.U16);
    Structure.Field field4 =
            new Structure.Field(TRIP_POS_ID, Structure.FieldType.S32);
    Structure structure = new Structure(field0, field1, field2, field3, field4);


    /**
     * Constructs an instance that gives access to the flattened data distributed between
     * the buffer array which contains the flattened connections and the succBuffer array,
     * which contains the following connections
     *
     * @param buffer the given buffer
     * @param succBuffer the given succbuffer
     */
    public BufferedConnections(ByteBuffer buffer, ByteBuffer succBuffer) {
        this.buffer = new StructuredBuffer(structure, buffer);
        this.succBuffer = succBuffer.asIntBuffer();
    }

    /**
     * Returns the index of the starting stop of the given index connection, if such
     * an index is less than the number of stations existing in the timetable, then it
     * represents a station index. Otherwise, it represents a track or platform index,
     * which can be calculated by subtracting the number of stations existing in the
     * timetable from the stop index.
     *
     * @param id the given index
     * @return the index of the starting stop of the given index connection
     * @throws IndexOutOfBoundsException if the index is invalid, not in the size
     *                                   returned by size()
     */
    @Override
    public int depStopId(int id) {
        return buffer.getU16(DEP_STOP_ID, id);
    }

    /**
     * Returns the start time of the given index connection, expressed in minutes
     * after midnight.
     *
     * @param id the given index
     * @return the start time of the given index connection, expressed in minutes
     * after midnight
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int depMins(int id) {
        return buffer.getU16(DEP_MINUTES, id);
    }

    /**
     * Returns the index of the arrival stop of the given index connection,
     * if such an index is less than the number of stations existing in the timetable,
     * then it represents a station index. Otherwise, it represents a track or
     * platform index, which can be calculated by subtracting the number of stations
     * existing in the timetable from the stop index.
     *
     * @param id the given index
     * @return the index of the arrival stop of the given index connection
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int arrStopId(int id) {
        return buffer.getU16(ARR_STOP_ID, id);
    }

    /**
     * Returns the arrival time of the given index connection,
     * expressed in minutes after midnight.
     *
     * @param id the given index
     * @return the arrival time of the given index connection,
     * expressed in minutes after midnight
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int arrMins(int id) {
        return buffer.getU16(ARR_MINUTES, id);
    }

    /**
     * Returns the index of the race to which the given index connection belongs
     *
     * @param id the given index
     * @return the index of the line to which the given index connection belongs
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int tripId(int id) {
        return unpack24(buffer.getS32(TRIP_POS_ID, id));
    }

    /**
     * Returns the position of the link with the given index in the journey
     * to which it belongs, the first connection in a trip has index 0.
     *
     * @param id the given index
     * @return the position of the link with the given index in the journey
     * to which it belongs, the first connection in a trip has index 0.
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int tripPos(int id) {
        return unpack8(buffer.getS32(TRIP_POS_ID, id));
    }

    /**
     * Returns the index of the connection following the one with the given
     * index in the trip to which it belongs, or the index of the first
     * connection in the trip if the connection with the given index is
     * the last in the trip.
     *
     * @param id the given index
     * @return the index of the connection following the one with the given
     * index in the trip to which it belongs, or the index of the first
     * connection in the trip if the connection with the given index is
     * the last in the trip.
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int nextConnectionId(int id) {
        return succBuffer.get(id);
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
