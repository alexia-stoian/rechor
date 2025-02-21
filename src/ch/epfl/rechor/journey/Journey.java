package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record Journey(List<Leg> legs) {
    public Journey{
        legs = List.copyOf(legs);

        for (int i = 1; i <= legs.size(); i++){
            if (legs.get(i).equals(legs.get(i+1)))
                throw new IllegalArgumentException();
            if(legs.get(i+1).depTime().isBefore(legs.get(i).arrTime()))
                throw new IllegalArgumentException();
            if(legs.get(i+1).depStop() != legs.get(i).arrStop())
                throw new IllegalArgumentException();
        }
    }


    public Stop depStop(){
        return legs.getFirst().arrStop();
    }
    public Stop arrStop(){
        return legs.getLast().arrStop();
    }

    public LocalDateTime depTime(){
        return legs.getFirst().depTime();
    }

    public LocalDateTime arrTime(){
        return legs.getLast().arrTime();
    }

    public Duration duration(){
        return Duration.between(depTime(), arrTime());
    }

    public sealed interface Leg {
        Stop depStop();
        LocalDateTime depTime();
        Stop arrStop();
        LocalDateTime arrTime();
        List<IntermediateStop> intermediateStops();
        default Duration duration(){
            return Duration.between(depTime(), arrTime());
        }

        record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime) {
            public IntermediateStop{
                Objects.requireNonNull(stop);
                Preconditions.checkArgument(arrTime, depTime);
            }
        }

        record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime, List<IntermediateStop> intermediateStops, Vehicle vehicle, String route, String destination) implements Leg {
            public Transport{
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
            public Foot{
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(arrStop);

                Preconditions.checkArgument(arrTime, depTime);
            }

            public List<IntermediateStop> intermediateStops(){
                return List.of();
            }

            public boolean isTransfer(){
                return Objects.equals(depStop.name(), arrStop.name());
            }
        }
    }
}
