package ch.epfl.rechor;

import java.time.LocalDateTime;

public final class Preconditions {
    private Preconditions() {}

    public static void checkArgument(boolean shouldBeTrue)
    {
        if (!shouldBeTrue)
            throw new IllegalArgumentException();
    }

    public static void checkArgument(double longitude, double latitude )
    {
        if(longitude>180||longitude<-180||latitude<-90||latitude>90)
            throw new IllegalArgumentException();
    }
    public static void checkArgument(LocalDateTime arrTime, LocalDateTime depTime)
    {
        if(arrTime.isBefore(depTime))
            throw new IllegalArgumentException();
    }

}
