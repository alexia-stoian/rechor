package ch.epfl.rechor;

/**
 * Packing of bits
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public class Bits32_24_8 {
    /**
     * Returns the 32-bit vector whose 24 most significant bits are bits24
     * and the 8 least significant bits are bits8.
     *
     * @param bits24 24 given bits
     * @param bits8  8 given bits
     * @return the 32-bit vector whose 24 most significant bits are bits24
     * and the 8 least significant bits are bits8
     * @throws IllegalArgumentException if either value requires more bits
     *                                  than it should
     */
    public static int pack(int bits24, int bits8) {
        boolean bits24FitsIn24Bits = (bits24 >> 24) == 0;
        boolean bits8FitsIn8Bits = (bits8 >> 8) == 0;

        Preconditions.checkArgument(bits24FitsIn24Bits);
        Preconditions.checkArgument(bits8FitsIn8Bits);

        return ( bits24 << 8 | bits8);
    }

    /**
     * Returns the 24 most significant bits of the given 32-bit vector.
     *
     * @param bits32 32 given bits
     * @return the 24 most significant bits of the given 32-bit vector
     */
    public static int unpack24(int bits32) {
        return bits32 >>> 8;
    }

    /**
     * Returns the 8 least significant bits of the 32-bit vector give.
     *
     * @param bits32 32 given bits
     * @return the 8 least significant bits of the 32-bit vector give
     */
    public static int unpack8(int bits32) {
        return bits32 & 0xFF;
    }
}
