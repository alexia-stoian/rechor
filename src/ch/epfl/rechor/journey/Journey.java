package ch.epfl.rechor.journey;

import java.util.List;

public record Journey(List<Leg> legs) {
    public Journey{
        legs = List.copyOf(legs);

    }
    public interface Leg {
        public record IntermediateStop(/* … attributs */) {
            /* … constructeur et/ou méthodes */
        }
        /* … autres enregistrements imbriqués, méthodes */
    }
    /* … constructeur et/ou méthodes */
}
