package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

import java.nio.ByteBuffer;

/**
 * Provides convenient access to flattened data stored in a byte
 * array, the structure of which is described by an instance of
 * Structure.
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public class StructuredBuffer {
    private final Structure structure;
    ByteBuffer buffer;
    /**
     * Constructs a structured array whose elements have the
     * given structure, and whose bytes are stored in the
     * "array" buffer.
     *
     * @param structure the given structure
     * @param buffer    the given buffer
     * @throws IllegalArgumentException if the number of bytes
     *                                  in this array is not a multiple
     *                                  of the total size of the structure
     */
    public StructuredBuffer(Structure structure, ByteBuffer buffer) {
        Preconditions.checkArgument(structure, buffer);
        this.structure = structure;
        this.buffer = buffer;
    }

    /**
     * Returns the number of elements the array contains
     *
     * @return the number of elements the array contains
     */
    public int size() {
        return this.buffer.capacity() / structure.totalSize();
    }

    /**
     * Returns the integer U8 corresponding to the index field
     * fieldIndex of the index element elementIndex of the array
     *
     * @param fieldIndex   the given field index
     * @param elementIndex the given element index
     * @return the integer U8 corresponding to the index field
     * fieldIndex of the index element elementIndex of the array
     * @throws IndexOutOfBoundsException if one of the two indexes is invalid
     */
    public int getU8(int fieldIndex, int elementIndex) {
        return Byte.toUnsignedInt(buffer.get(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Returns the integer U16 corresponding to the index field fieldIndex
     * of the index element elementIndex of the array
     *
     * @param fieldIndex   the given field index
     * @param elementIndex the given element index
     * @return the integer U16 corresponding to the index field fieldIndex
     * of the index element elementIndex of the array
     * @throws IndexOutOfBoundsException if one of the two indexes is invalid
     */


    public int getU16(int fieldIndex, int elementIndex) {
        return Short.toUnsignedInt(buffer.getShort(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Returns the integer S32 corresponding to the index field fieldIndex
     * of the index elementIndex of the array
     *
     * @param fieldIndex   the given field index
     * @param elementIndex the given element index
     * @return the integer S32 corresponding to the index field fieldIndex
     * of the index elementIndex of the array
     * @throws IndexOutOfBoundsException if one of the two indexes is invalid
     */
    public int getS32(int fieldIndex, int elementIndex) {
        return buffer.getInt(structure.offset(fieldIndex, elementIndex));
    }

}
