package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Transfers;

import java.nio.ByteBuffer;
import java.util.NoSuchElementException;

/**
 * Provides access to a transfers table represented in a flattened manner
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public final class BufferedTransfers implements Transfers {
    private static final int DEP_STATION_ID = 0;
    private static final int ARR_STATION_ID = 1;
    private static final int TRANSFER_MINUTES = 2;
    private final StructuredBuffer buffer;
    Structure.Field field0 =
            new Structure.Field(DEP_STATION_ID, Structure.FieldType.U16);
    Structure.Field field1 =
            new Structure.Field(ARR_STATION_ID, Structure.FieldType.U16);
    Structure.Field field2 =
            new Structure.Field(TRANSFER_MINUTES, Structure.FieldType.U8);
    Structure structure = new Structure(field0, field1, field2);
    private int[] range;

    /**
     * Constructs an instance that gives access to the flattened data
     * available in the buffer array.
     *
     * @param buffer the given buffer
     */
    public BufferedTransfers(ByteBuffer buffer) {
        this.buffer = new StructuredBuffer(structure, buffer);
        int capacity = 0;
        for (int i = 0; i < this.buffer.size(); i++) {
            capacity = Math.max(capacity, this.buffer.getU16(ARR_STATION_ID, i));
        }
        int start = 0;
        if (this.size() != 0) {
            range = new int[capacity + 1];
            range[this.buffer.getU16(ARR_STATION_ID, 0)] = PackedRange.pack(0, 1);
        }
        for (int i = 1; i < this.buffer.size(); i++) {
            if (this.buffer.getU16(ARR_STATION_ID, i) != this.buffer.getU16(ARR_STATION_ID, i - 1))
            {
                range[this.buffer.getU16(ARR_STATION_ID, i - 1)] =
                        PackedRange.pack(start, i);
                start = i;
            }
        }
        if (this.size() > 1) {
            range[this.buffer.getU16(ARR_STATION_ID, this.buffer.size() - 1)]
                    = PackedRange.pack(start, this.buffer.size());
        }
    }

    /**
     * Returns the index of the departure station of the given index change
     *
     * @param id the given index
     * @return the index of the departure station of the given index change
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int depStationId(int id) {
        return buffer.getU16(DEP_STATION_ID, id);
    }

    /**
     * Returns the duration, in minutes, of the given index change.
     *
     * @param id the given index
     * @return the duration, in minutes, of the given index change
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int minutes(int id) {
        return buffer.getU8(TRANSFER_MINUTES, id);
    }

    /**
     * Returns the packed range of indexes of changes whose arrival
     * station is that of the given index.
     *
     * @param stationId the given index
     * @return the packed range of indexes of changes whose arrival
     * station is that of the given index
     * @throws IndexOutOfBoundsException if the index is invalid,
     *                                   not in the size returned by size()
     */
    @Override
    public int arrivingAt(int stationId) {
        return range[stationId];
    }

    /**
     * Returns the duration, in minutes, of the change between the
     * two stations of given indexes.
     *
     * @param depStationId the given index of the departure station
     * @param arrStationId the given index of the arrival station
     * @return the duration, in minutes, of the change between the
     * two stations of given indexes
     * @throws IndexOutOfBoundsException if the indexes are invalid,
     *                                   not in the size returned by size()
     * @throws NoSuchElementException    if no change is possible between
     *                                   these two stations.
     */
    @Override
    public int minutesBetween(int depStationId, int arrStationId) {
        int start = PackedRange.startInclusive(range[arrStationId]);
        int end = PackedRange.endExclusive(range[arrStationId]);
        for (int i = start; i < end; i++) {
            if (this.buffer.getU16(DEP_STATION_ID, i) == depStationId) {
                return this.buffer.getU8(TRANSFER_MINUTES, i);
            }
        }
        throw new NoSuchElementException();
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
