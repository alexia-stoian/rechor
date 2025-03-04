/**
 * Manipulation of augmented optimization criteria
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
package ch.epfl.rechor.journey;

import jdk.jfr.Unsigned;

public class PackedCriteria {
    /**
     * Returns the long value resulting from packaging the given arrival time, number of changes, and "payload".
     *
     * @param arrMins the time of arrival
     * @param changes the number of changes
     * @param payload the payload
     * @return the long value resulting from packaging the given arrival time, number of changes, and "payload"
     * @throws IllegalArgumentException if the arrival time is invalid, or if the number of changes does not fit in 7 bits
     */
    public static long pack(int arrMins, int changes, int payload) {
        if (arrMins >= 2880 || arrMins < -240) throw new IllegalArgumentException();
        boolean changesFitsIn7Bits = (changes >> 7) == 0;
        if (!changesFitsIn7Bits) throw new IllegalArgumentException();
        arrMins = arrMins + 240;
        return  ((long) (arrMins & 0xFFF) << 39) | ((long) (changes & 0x7F) << 32) | (payload & 0xFFFFFFFFL);
    }

    /**
     * Returns true iff the given packaged criteria includes a departure time.
     *
     * @param criteria the given packaged criteria
     * @return true iff the given packaged criteria includes a departure time
     */
    public static boolean hasDepMins(long criteria) {
        return ((criteria >>> 51) & 0xFFF) != 0;
    }

    /**
     * Returns the start time (in minutes after midnight) of the given packed criteria.
     *
     * @param criteria the given criteria
     * @return the start time (in minutes after midnight) of the given packed criteria
     * @throws IllegalArgumentException if these criteria do not include a departure time
     */
    public static int depMins(long criteria) {
        if (!hasDepMins(criteria)) throw new IllegalArgumentException();
        int p  =(int) (criteria >>> 51) ;//& 0xFFF;//p=4095-ora
        System.out.println(p);
        //System.out.println("ora:" + p);
        return (-p+4095);
    }

    /**
     * Returns the arrival time (in minutes after midnight) of the given packaged criteria.
     *
     * @param criteria the given criteria
     * @return the arrival time (in minutes after midnight) of the given packaged criteria
     */
    public static int arrMins(long criteria) {
        int p = (int) (criteria >> 39) & 0xFFF;
        return p - 240;
    }

    /**
     * Returns the number of changes of the given packaged criteria.
     *
     * @param criteria the given criteria
     * @return the number of changes of the given packaged criteria
     */
    public static int changes(long criteria) {
        return (int) (criteria >> 32) & 0x7F;
    }

    /**
     * Returns the “payload” associated with the given packaged criteria.
     *
     * @param criteria the given criteria
     * @return the “payload” associated with the given packaged criteria
     */
    public static int payload(long criteria) {
        return (int) criteria;
    }

    /**
     * Returns true iff the first packed criteria dominate or are equal to the second.
     *
     * @param criteria1 first given criteria
     * @param criteria2 second given criteria
     * @return true iff the first packed criteria dominate or are equal to the second
     * @throws IllegalArgumentException if one set of criteria has a departure time but the other does not
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2) {
        if (!hasDepMins(criteria1) && hasDepMins(criteria2)) throw new IllegalArgumentException();
        if (!hasDepMins(criteria2) && hasDepMins(criteria1)) throw new IllegalArgumentException();
        if (!hasDepMins(criteria1) && !hasDepMins(criteria2)) {
            return (arrMins(criteria1) <= arrMins(criteria2)) && (changes(criteria1) <= changes(criteria2));
        }
        return (depMins(criteria1) <= depMins(criteria2)) && (arrMins(criteria1) <= arrMins(criteria2)) && (changes(criteria1) <= changes(criteria2));
    }

    /**
     * Returns packaged criteria identical to those given, but without departure time.
     *
     * @param criteria the given criteria
     * @return packaged criteria identical to those given, but without departure time
     */
    public static long withoutDepMins(long criteria) {
        return (~(0xFFFL << 51)) & criteria;
    }

    /**
     * Returns the packaged criteria identical to those given, but with the given departure time.
     *
     * @param criteria the given criteria
     * @param depMins1 the departure time
     * @return the packaged criteria identical to those given, but with the given departure time
     */
    public static long withDepMins(long criteria, int depMins1) {
        long criteriaNew = withoutDepMins(criteria);
        return criteriaNew | ((long) (depMins1+ 240) << 51);
    }

    /**
     * Returns the packaged criteria identical to those given, but with one more change.
     *
     * @param criteria the given criteria
     * @return the packaged criteria identical to those given, but with one more change
     */
    public static long withAdditionalChange(long criteria) {
        long criteriaNew = (~(0x7FL << 32)) & criteria;
        return criteriaNew | ((long) (changes(criteria) + 1) << 32);
    }

    /**
     * Returns the packaged criteria identical to the given ones, but with the given "payload".
     *
     * @param criteria the given criteria
     * @param payload1 the given payload
     * @return the packaged criteria identical to the given ones, but with the given "payload"
     */
    public static long withPayload(long criteria, int payload1) {
        long criteriaNew = criteria & ~0xFFFFFFFFL;
        return criteriaNew | (long) payload1;
    }
}
