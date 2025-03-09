/**
 * Facilitates the description of the structure of flattened data
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor.timetable.mapped;

public class Structure {
    private final int totalSize;
    private int[] offsets;

    /**
     * Constructs a new structure.
     *
     * @param fields the given fields
     * @throws IllegalArgumentException if the fields are noy given in order
     */
    public Structure(Field... fields) {
        int contor = 0;
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].index() != i) throw new IllegalArgumentException();

            int bytes = switch (fields[i].type()) {
                case U8 -> 1;
                case U16 -> 2;
                case S32 -> 4;
            };

            offsets[i] = contor;
            contor = contor + bytes;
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
     */
    public int offset(int fieldIndex, int elementIndex) {
        if (fieldIndex >= offsets.length) throw new IndexOutOfBoundsException();
        return elementIndex * totalSize + offsets[fieldIndex];
    }

    public enum FieldType {
        U8, U16, S32
    }

    /**
     * @param index the field index in the structure
     * @param type  the type of field
     */
    public record Field(int index, FieldType type) {
        /**
         * Constructs a new field.
         *
         * @throws NullPointerException if type is null.
         */
        public Field {
            if (type == null) throw new NullPointerException();
        }
    }
}
