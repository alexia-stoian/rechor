package ch.epfl.rechor.journey;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

import static ch.epfl.rechor.journey.PackedCriteria.dominatesOrIsEqual;
import static ch.epfl.rechor.journey.PackedCriteria.withPayload;

/**
 * Represents a Pareto frontier of optimization criteria
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */
public class ParetoFront {
    public static ParetoFront EMPTY = new ParetoFront(new long[]{});
    final long[] tuples;

    /**
     * Constructor takes as an argument an array of type long[]
     * containing the packed criteria.
     *
     * @param prive the boundary tuples are stored in packed form
     */
    private ParetoFront(long[] prive) {
        this.tuples = prive;
    }

    /**
     * Returns the size of the Pareto frontier, i.e. the number of tuples
     * (pairs or triplets of optimization criteria) it contains.
     *
     * @return the size of the Pareto frontier, i.e. the number of tuples
     * (pairs or triplets of optimization criteria) it contains
     */

    public int size() {
        return this.tuples.length;
    }

    /**
     * Returns the packed optimization criteria whose arrival time
     * and number of changes are the given ones.
     *
     * @param arrMins arrival time
     * @param changes number of changes
     * @return the packed optimization criteria whose arrival time
     * and number of changes are the given ones
     * @throws NoSuchElementException if these criteria are not part
     *                                of the boundary
     */

    public long get(int arrMins, int changes) {
        for (long t : tuples) {
            int arrival = PackedCriteria.arrMins(t);
            int ch = PackedCriteria.changes(t);
            if (arrival == arrMins && ch == changes) {
                return t;
            }
        }
        throw new NoSuchElementException();
    }

    /**
     * Calls the accept method of the given LongConsumer action
     * with each of the boundary criteria, in order.
     *
     * @param action the given action
     */
    public void forEach(LongConsumer action) {
        for (long i : tuples) {
            action.accept(i);
        }
    }

    /**
     * Represents a Pareto frontier builder.
     */

    public static class Builder {
        private static final int capacity = 0;
        private long[] tuples;
        private int size;

        /**
         * A builder whose boundary under construction is empty.
         */
        public Builder() {
            this.tuples = new long[capacity];
            this.size = 0;
        }

        /**
         * A new builder with the same attributes as the one received
         * as an argument (copy builder).
         *
         * @param other given builder
         */
        public Builder(Builder other) {
            this.tuples = other.tuples.clone();
            this.size = other.size;
        }

        /**
         * Returns true iff the boundary being constructed is empty.
         *
         * @return true iff the boundary being constructed is empty
         */
        public boolean isEmpty() {
            return this.size == 0;
        }

        /**
         * Clears the boundary being constructed by deleting all its elements.
         *
         * @return clears the boundary being constructed by deleting all its elements
         */
        public Builder clear() {
            this.size = 0;
            return this;
        }

        /**
         * Adds the given tuple of packed criteria to the boundary; this addition is only
         * done if the new tuple is not dominated or equal to one of the boundary, and any
         * existing tuples dominated by the new one are removed from it.
         *
         * @param packedTuple given tuple of packed criteria
         * @return the new builder
         */
        public Builder add(long packedTuple) {
            boolean isDominated = false;
            boolean[] mustErase = new boolean[this.size];
            int noErased = 0;

            // For dominance checks, mask out payload by setting it to all ones, but
            // keep original payload of the new tuple intact for storage
            long packedTupleWithoutPayload = PackedCriteria.withPayload(packedTuple, 0xFFFFFFFF);

            for (int i = 0; i < this.size; i++) {
                long existingTupleWithoutPayload = PackedCriteria.withPayload(tuples[i], 0xFFFFFFFF);

                if (!(PackedCriteria.dominatesOrIsEqual(existingTupleWithoutPayload, packedTupleWithoutPayload)
                        && PackedCriteria.dominatesOrIsEqual(packedTupleWithoutPayload, existingTupleWithoutPayload))) {
                    if (PackedCriteria.dominatesOrIsEqual(existingTupleWithoutPayload, packedTupleWithoutPayload)) {
                        isDominated = true;
                    } else if (PackedCriteria.dominatesOrIsEqual(packedTupleWithoutPayload, existingTupleWithoutPayload)) {
                        mustErase[i] = true;
                        noErased++;
                    }
                } else {
                    // Tuples are equal, so don't add duplicate
                    return this;
                }
            }
            if (isDominated) {
                return this;
            }

            long[] newTuples = new long[this.size - noErased + 1];
            int index = 0;
            for (int i = 0; i < this.size; i++) {
                if (!mustErase[i]) {
                    newTuples[index++] = tuples[i];
                }
            }
            newTuples[index] = packedTuple;  // Store the original tuple WITH its payload intact!
            this.size = this.size - noErased + 1;
            this.tuples = Arrays.copyOf(newTuples, this.size);

            Arrays.sort(tuples);

            return this;
        }
//        public Builder add(long packedTuple) {
//            boolean isDominated = false;
//            boolean[] mustErase = new boolean[this.size];
//            int noErased = 0;
//            long newPackedTuple = PackedCriteria.withPayload(packedTuple, 0xFFFFFFFF);
//
//            for (int i = 0; i < this.size; i++) {
//                long payloadTuple = PackedCriteria.withPayload(tuples[i], 0xFFFFFFFF);
//                if (!(PackedCriteria.dominatesOrIsEqual(tuples[i], packedTuple) &&PackedCriteria.dominatesOrIsEqual(packedTuple, tuples[i]))) {
//                    if (PackedCriteria.dominatesOrIsEqual(tuples[i], packedTuple)) {
//                        isDominated = true;
//                    } else if (PackedCriteria.dominatesOrIsEqual(packedTuple, tuples[i])) {
//                        mustErase[i] = true;
//                        noErased++;
//                    }
//                } else {
//                    return this;
//                }
//            }
//            if (isDominated) {
//                return this;
//            }
//            long[] newTuples = new long[this.size - noErased + 1];
//            int index = 0;
//            for (int i = 0; i < this.size; i++) {
//                if (!mustErase[i]) {
//                    newTuples[index++] = tuples[i];
//                }
//            }
//            newTuples[index] = packedTuple;
//            this.size = this.size - noErased + 1;
//            this.tuples = Arrays.copyOf(newTuples, this.size);
//            Arrays.sort(tuples);
//            return this;
//        }
//        public Builder add(long newTuple) {
//            int payload = PackedCriteria.payload(newTuple);
//            newTuple = withPayload(newTuple, Integer.MAX_VALUE);
//            int insertPos = 0;
//            while (insertPos < size && tuples[insertPos] < newTuple) {
//                if (dominatesOrIsEqual(tuples[insertPos], newTuple)) {
//                    return this;
//                }
//                insertPos++;
//            }
//
//            if (size == tuples.length) {
//                tuples = Arrays.copyOf(tuples, tuples.length * 3 / 2 + 1);
//            }
//
//            System.arraycopy(tuples, insertPos, tuples, insertPos + 1, size - insertPos);
//
//            newTuple = withPayload(newTuple, payload);
//
//            tuples[insertPos] = newTuple;
//
//            size++;
//
//            int j = insertPos + 1;
//            for (int i = insertPos + 1; i < size; i++) {
//                if (dominatesOrIsEqual(tuples[insertPos], tuples[i])) {
//                    continue;
//                }
//                if (j != i) tuples[j] = tuples[i];
//                j++;
//            }
//            size = j;
//            return this;
//        }
        /**
         * Adds to the boundary a tuple of augmented criteria having the given arrival
         * time, number of changes and payload, but no departure time; the addition
         * is done in the same way as in the previous method.
         *
         * @param arrMins the given arrival time
         * @param changes the given number of changes
         * @param payload the given payload
         * @return the new builder
         */
        public Builder add(int arrMins, int changes, int payload) {
            return add(PackedCriteria.pack(arrMins, changes, payload));
        }

        /**
         * Adds to the boundary all tuples present in the boundary being constructed
         * by the given builder.
         *
         * @param other the given builder
         * @return the new builder
         */
        public Builder addAll(Builder other) {
            for (int i = 0; i < other.size; i++) {
                add(other.tuples[i]);
            }
            return this;
        }

        /**
         * Returns true iff each of the tuples of the given boundary, once its departure
         * time is set to the given one, is dominated by, or equal to, at least one
         * tuple of the receiver (the receiver being the object to which the method is
         * applied).
         *
         * @param that    the given builder
         * @param depMins the given departure minutes
         * @return true iff each of the tuples of the given boundary, once its departure
         * time is set to the given one, is dominated by, or equal to, at least one
         * tuple of the receiver
         */
        public boolean fullyDominates(Builder that, int depMins) {
            for (int i = 0; i < that.size; i++) {
                long packed = PackedCriteria.withDepMins(that.tuples[i], depMins);
                boolean isDominated = false;
                for (int j = 0; j < this.size; j++) {
                    if (dominatesOrIsEqual(this.tuples[j], packed)) {
                        isDominated = true;
                        break;
                    }
                }
                if (!isDominated) {
                    return false;
                }
            }
            return true;
        }

        /**
         * Does the same thing as ParetoFront's forEach method.
         *
         * @param action the given action
         */
        public void forEach(LongConsumer action) {
            for (int i = 0; i < size; i++) {
                action.accept(tuples[i]);
            }
        }

        /**
         * Returns the Pareto frontier being constructed by this builder.
         *
         * @return the Pareto frontier being constructed by this builder
         */

        public ParetoFront build() {
            return new ParetoFront(this.tuples);
        }

    }
}
