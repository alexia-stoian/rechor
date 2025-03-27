/**
 * Provides convenient access to flattened data stored in a byte array, the structure of which is described
 * by an instance of Structure.
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

import java.nio.ByteBuffer;

public class StructuredBuffer {
    ByteBuffer buffer;
    private final Structure structure;


    /**
     * Constructs a structured array whose elements have the given structure, and whose bytes are stored in the "array"
     * buffer, or raises a IllegalArgumentException if the number of bytes in this array is not a multiple of the total
     * size of the structure.
     * @param structure the given structure
     * @param buffer the given buffer
     */
    public StructuredBuffer(Structure structure, ByteBuffer buffer) {
        Preconditions.checkArgument(structure, buffer);
        this.structure = structure;
        this.buffer = buffer;
    }

    /**
     *Returns the number of elements the array contains
     */
    public int size() {
        return this.buffer.capacity() / structure.totalSize();
    }

    /**
     * Returns the integer U8 corresponding to the index field fieldIndex of the index element elementIndex of the array,
     *  or throws IndexOutOfBoundsException if one of the two indexes is invalid.
     * @param fieldIndex the given field index
     * @param elementIndex the given element index
     * @return the integer U8 corresponding to the index field fieldIndex of the index element elementIndex of the array,
     *     or throws IndexOutOfBoundsException if one of the two indexes is invalid
     */
    public int getU8(int fieldIndex, int elementIndex) {
        return Byte.toUnsignedInt(buffer.get(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Returns the integer U16 corresponding to the index field fieldIndex of the index element elementIndexof the array,
     *  or throws IndexOutOfBoundsException if one of the two indexes is invalid
     * @param fieldIndex the given field index
     * @param elementIndex the given element index
     */
    public int getU16(int fieldIndex, int elementIndex) {
        return Short.toUnsignedInt(buffer.getShort(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Returns the integer S32 corresponding to the index field fieldIndex of the index element elementIndexof the array,
     *  or throws IndexOutOfBoundsException if one of the two indexes is invalid
     * @param fieldIndex the given field index
     * @param elementIndex the given element index
     */
    public int getS32(int fieldIndex, int elementIndex) {
        return buffer.getInt(structure.offset(fieldIndex, elementIndex));

    }

}
