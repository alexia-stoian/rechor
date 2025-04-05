package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Represents a journey consisting of multiple legs.
 *
 * @param legs the stages of the journey
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

public record Journey(List<Leg> legs) {
    /**
     * Constructs a journey
     *
     * @throws IllegalArgumentException if the list of legs is null,
     *                                  or if the legs on foot do not
     *                                  alternate with those by transport,
     *                                  or if for all legs except the first,
     *                                  the time of departure precedes the
     *                                  time of arrival of the previous one,
     *                                  or if for all legs except the first,
     *                                  the start stop is not identical to
     *                                  the finish stop of the previous one
     * @see Journey
     */
    public Journey {
        Preconditions.checkArgument(legs);
        legs = List.copyOf(legs);
    }

    /**
     * Returns the starting stop of the journey.
     *
     * @return the starting stop of the journey
     */
    public Stop depStop() {
        return legs.getFirst().depStop();
    }

    /**
     * Returns the arrival stop of the journey.
     *
     * @return the arrival stop of the journey
     */
    public Stop arrStop() {
        return legs.getLast().arrStop();
    }

    /**
     * Returns the departure date/time of the journey.
     *
     * @return the departure date/time of the journey
     */
    public LocalDateTime depTime() {
        return legs.getFirst().depTime();
    }

    /**
     * Returns the date/time of arrival of the journey.
     *
     * @return the date/time of arrival of the journey
     */
    public LocalDateTime arrTime() {
        return legs.getLast().arrTime();
    }

    /**
     * Returns the duration of the journey.
     *
     * @return the duration of the journey
     */
    public Duration duration() {
        return Duration.between(depTime(), arrTime());
    }

    /**
     * Represents a stage/leg of the journey
     */
    public sealed interface Leg {
        /**
         * Returns the starting stop of the step.
         *
         * @return the starting stop of the step
         */
        Stop depStop();

        /**
         * Returns the date/time of departure of the stage.
         *
         * @return the date/time of departure of the stage
         */
        LocalDateTime depTime();

        /**
         * Returns the arrival stop of the stage.
         *
         * @return the arrival stop of the stage
         */
        Stop arrStop();

        /**
         * Returns the date/time of arrival of the stage.
         *
         * @return the date/time of arrival of the stage
         */
        LocalDateTime arrTime();

        /**
         * Returns the list of intermediate stops of the stage,
         * the type IntermediateStop.
         *
         * @return the list of intermediate stops of the stage,
         * the type IntermediateStop
         */
        List<IntermediateStop> intermediateStops();

        /**
         * Returns the duration of the stage.
         *
         * @return the duration of the stage
         */
        default Duration duration() {
            return Duration.between(depTime(), arrTime());
        }


        /**
         * Represents an intermediate stop of a leg
         *
         * @param stop    the intermediate stop in question
         * @param arrTime the date/time of arrival at the stop
         * @param depTime the date/time of departure of the stop
         */

        record IntermediateStop(Stop stop,
                                LocalDateTime arrTime,
                                LocalDateTime depTime) {
            /**
             * Constructs an intermediate stop
             *
             * @throws NullPointerException     if stop is null
             * @throws IllegalArgumentException if the departure date/time
             * is not earlier than the arrival date/time
             * @see IntermediateStop
             */
            public IntermediateStop {
                Objects.requireNonNull(stop);
                Preconditions.checkArgument(depTime, arrTime);
            }
        }

        /**
         * Represents a leg made of public transport
         *
         * @param depStop           the starting point of the stage
         * @param depTime           the date/time of departure of the stage
         * @param arrStop           the arrival stop of the stage
         * @param arrTime           the date/time of arrival at the stage
         * @param intermediateStops any intermediate stops during the stage
         * @param vehicle           the type of vehicle used for this stage
         * @param route             the name of the line on which the vehicle
         *                          used for this stage operates
         * @param destination       the name of the final destination
         *                          of the vehicle used for this stage
         */
        record Transport(Stop depStop,
                         LocalDateTime depTime,
                         Stop arrStop,
                         LocalDateTime arrTime,
                         List<IntermediateStop> intermediateStops,
                         Vehicle vehicle,
                         String route,
                         String destination) implements Leg {
            /**
             * Constructs a leg carried out by public transport
             *
             * @throws IllegalArgumentException if the arrival date/time is
             *                                  not earlier than the departure date/time
             * @throws NullPointerException     if one of the attributes is null
             * @see Transport
             */
            public Transport {
                intermediateStops = List.copyOf(intermediateStops);
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(vehicle);
                Objects.requireNonNull(route);
                Objects.requireNonNull(destination);
                Preconditions.checkArgument(arrTime, depTime);
            }
        }

        /**
         * Represents a leg carried out on foot
         *
         * @param depStop the starting point of the stage
         * @param depTime the date/time of departure of the stage
         * @param arrStop the arrival stop of the stage
         * @param arrTime the date/time of arrival of the stage
         */
        record Foot(Stop depStop,
                    LocalDateTime depTime,
                    Stop arrStop,
                    LocalDateTime arrTime) implements Leg {
            /**
             * Constructs a stage carried out on foot
             *
             * @throws IllegalArgumentException if the arrival date/time is
             *                                  not earlier than the departure date/time
             * @throws NullPointerException     if one of the attributes is null
             * @see Foot
             */
            public Foot {
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(arrStop);
                Preconditions.checkArgument(arrTime, depTime);
            }

            /**
             * Returns an empty list.
             *
             * @return an empty list
             */
            public List<IntermediateStop> intermediateStops() {
                return List.of();
            }

            /**
             * Returns true if the step is a change within the same station
             *
             * @return true if the step is a change within the same station
             */
            public boolean isTransfer() {
                return Objects.equals(depStop.name(), arrStop.name());
            }
        }
    }
}
