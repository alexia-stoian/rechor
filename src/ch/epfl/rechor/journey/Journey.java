/**
 * A journey including Legs and Intermediate Stops
 *
 * @author Alexia Teodora Stoian (400482)
 * @author Diana-Andreea Ionita (392170)
 */

package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @param legs the stages of the journey
 */
public record Journey(List<Leg> legs) {
    /**
     * A journey is constructed
     *
     * @throws IllegalArgumentException if the stages are null, or if the order of the stages is invalid, in terms of time, location and means of transport
     */
    public Journey {
        if (legs.isEmpty()) throw new IllegalArgumentException();
        legs = List.copyOf(legs);

        for (int i = 1; i < legs.size(); i++) {
            if (legs.get(i - 1).getClass() == legs.get(i).getClass()) throw new IllegalArgumentException();
            if (legs.get(i).depTime().isBefore(legs.get(i - 1).arrTime())) throw new IllegalArgumentException();
            if (legs.get(i).depStop() != legs.get(i - 1).arrStop()) throw new IllegalArgumentException();
        }
    }

    /**
     * Returns the starting stop of the stage.
     *
     * @return the starting stop of the stage
     */
    public Stop depStop() {
        return legs.getFirst().depStop();
    }

    /**
     * Returns the arrival stop of the stage.
     *
     * @return the arrival stop of the stage
     */
    public Stop arrStop() {
        return legs.getLast().arrStop();
    }

    /**
     * Returns the departure date/time of the stage.
     *
     * @return the departure date/time of the stage
     */
    public LocalDateTime depTime() {
        return legs.getFirst().depTime();
    }

    /**
     * Returns the date/time of arrival of the stage.
     *
     * @return the date/time of arrival of the stage
     */
    public LocalDateTime arrTime() {
        return legs.getLast().arrTime();
    }

    /**
     * Returns the duration of the step.
     *
     * @return the duration of the step
     */
    public Duration duration() {
        return Duration.between(depTime(), arrTime());
    }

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
         * Returns the list of intermediate stops of the stage, the type IntermediateStop.
         *
         * @return the list of intermediate stops of the stage, the type IntermediateStop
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
         * @param stop    the intermediate stop in question
         * @param arrTime the date/time of arrival at the stop
         * @param depTime the date/time of departure of the stop
         */

        record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime) {
            /**
             * An intermediate stop is constructed, checking that it is not null
             *
             * @throws IllegalArgumentException if the departure date/time is not earlier than the arrival date/time
             */
            public IntermediateStop {
                Objects.requireNonNull(stop);
                if (depTime.isBefore(arrTime)) throw new IllegalArgumentException();
            }
        }

        /**
         * @param depStop           the starting point of the stage
         * @param depTime           the date/time of departure of the stage,
         * @param arrStop           the arrival stop of the stage
         * @param arrTime           the date/time of arrival at the stage
         * @param intermediateStops any intermediate stops during the stage
         * @param vehicle           the type of vehicle used for this stage
         * @param route             the name of the line on which the vehicle used for this stage operates
         * @param destination       the name of the final destination of the vehicle used for this stage
         */
        record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime,
                         List<IntermediateStop> intermediateStops, Vehicle vehicle, String route,
                         String destination) implements Leg {
            /**
             * A stage carried out by public transport
             *
             * @throws IllegalArgumentException if the arrival date/time is not earlier than the departure date/time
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
         * @param depStop the starting point of the stage
         * @param depTime the date/time of departure of the stage,
         * @param arrStop the arrival stop of the stage
         * @param arrTime the date/time of arrival of the stage
         */
        record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime) implements Leg {
            /**
             * A stage carried out on foot
             *
             * @throws IllegalArgumentException if the arrival date/time is not earlier than the departure date/time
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
