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
     * @param legs
     *            the stages of the journey
     */
public record Journey(List<Leg> legs) {
    /**
     * A journey is constructed
     *
     * @throws IllegalArgumentException
     *             if the stages are null, or if the order of the stages is invalid, in terms of time and location
     *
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
     * Retourne le numérateur de ce nombre rationnel.
     * @return le numérateur de ce nombre rationnel
     */
    public Stop depStop() {
        return legs.getFirst().depStop();
    }

    public Stop arrStop() {
        return legs.getLast().arrStop();
    }

    public LocalDateTime depTime() {
        return legs.getFirst().depTime();
    }

    public LocalDateTime arrTime() {
        return legs.getLast().arrTime();
    }

    public Duration duration() {
        return Duration.between(depTime(), arrTime());
    }

    public sealed interface Leg {
        Stop depStop();

        LocalDateTime depTime();

        Stop arrStop();

        LocalDateTime arrTime();

        List<IntermediateStop> intermediateStops();

        default Duration duration() {
            return Duration.between(depTime(), arrTime());
        }

        record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime) {
            public IntermediateStop {
                Objects.requireNonNull(stop);
                if (depTime.isBefore(arrTime)) throw new IllegalArgumentException();
            }
        }

        record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime,
                         List<IntermediateStop> intermediateStops, Vehicle vehicle, String route,
                         String destination) implements Leg {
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

        record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime) implements Leg {
            public Foot {
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(arrStop);
                Preconditions.checkArgument(arrTime, depTime);

            }

            public List<IntermediateStop> intermediateStops() {
                return List.of();
            }

            public boolean isTransfer() {
                return Objects.equals(depStop.name(), arrStop.name());
            }
        }
    }
}
