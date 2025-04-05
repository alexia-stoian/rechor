package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

import java.util.Objects;

/**
 * Facilitates the description of the structure of flattened data
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public class Structure {
    private final int totalSize;
    private final int[] offsets;

    /**
     * Constructs a new structure.
     *
     * @param fields the given fields
     * @throws IllegalArgumentException if the fields are not given in order
     */
    public Structure(Field... fields) {
        offsets = new int[fields.length];
        int contor = 0;
        Preconditions.checkArgument(fields);
        for (int i = 0; i < fields.length; i++) {
            int bytes = switch (fields[i].type()) {
                case U8 -> 1;
                case U16 -> 2;
                case S32 -> 4;
            };
            offsets[i] = contor;
            contor += bytes;
        }
        this.totalSize = contor;
    }

    /**
     * Returns an instance of Field with the given attributes.
     *
     * @param index the field index in the structure
     * @param type  the type of field
     * @return an instance of Field with the given attributes
     */
    public static Field field(int index, FieldType type) {
        return new Field(index, type);
    }

    /**
     * Returns the total size, in bytes, of the structure.
     *
     * @return the total size, in bytes, of the structure
     */
    public int totalSize() {
        return totalSize;
    }

    /**
     * Returns the index, in the byte array containing the flattened data,
     * of the first byte of the field with index fieldIndex of the element
     * with index elementIndex.
     *
     * @param fieldIndex   the given field index
     * @param elementIndex the given element index
     * @return the index of the first byte of the field with index fieldIndex
     * of the element with index elementIndex.
     * @throws IndexOutOfBoundsException if the fieldIndex is not valid
     */
    public int offset(int fieldIndex, int elementIndex) {
        return elementIndex * totalSize + offsets[fieldIndex];
    }

    /**
     * Represents the three possible field types, namely U8 , U16 and S32.
     */
    public enum FieldType {
        U8,
        U16,
        S32
    }

    /**
     * Represents a field
     *
     * @param index the field index in the structure
     * @param type  the type of field
     */
    public record Field(int index, FieldType type) {
        /**
         * Constructs a new field.
         *
         * @throws NullPointerException if type is null.
         * @see Field
         */
        public Field {
            Objects.requireNonNull(type);
        }
    }
}
