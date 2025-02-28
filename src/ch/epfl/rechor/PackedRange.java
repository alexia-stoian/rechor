/**
 * The range of integers and its length
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
package ch.epfl.rechor;

public class PackedRange {
    /**
     * Returns the value representing the range of integers.
     *
     * @return the value representing the range of integers
     * @throws IllegalArgumentException
     *           if this interval cannot be packed
     */
    public static int pack(int startInclusive, int endExclusive){
        if ( startInclusive < 0 || startInclusive >> 24 != 0 )
            throw new IllegalArgumentException();
        if ((endExclusive - startInclusive) >> 8 != 0)
            throw new IllegalArgumentException();
        return Bits32_24_8.pack(startInclusive, (endExclusive - startInclusive));
    }
    /**
     * Returns the length of the given packed integer range.
     *
     * @return the length of the given packed integer range
     */
    public static int length(int interval){
        return Bits32_24_8.unpack8(interval);
    }
    /**
     * Returns the start of the given packed integer range
     *
     * @return the start of the given packed integer range
     */
    public static int startInclusive(int interval){
        return Bits32_24_8.unpack24(interval);
    }
    /**
     * Returns the smallest integer strictly greater than all integers in the interval.
     *
     * @return the smallest integer strictly greater than all integers in the interval
     */
    public static int endExclusive(int interval){
        return startInclusive(interval) + length(interval);
    }
}
