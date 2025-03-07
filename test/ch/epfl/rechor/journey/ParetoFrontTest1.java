package ch.epfl.rechor.journey;

import static org.junit.jupiter.api.Assertions.*;
public class ParetoFrontTest1 {
    public static void main(String[] args) {

        long criteria1 = PackedCriteria.pack(480, 3, 1);
        long criteria2 = PackedCriteria.pack(480, 4,  2);
        long criteria3 = PackedCriteria.pack(481, 2, 3);
        long criteria4 = PackedCriteria.pack(482, 1, 4);
        long criteria5 = PackedCriteria.pack(483, 0, 5);
        long criteria6 = PackedCriteria.pack(484, 1, 6);
        ParetoFront.Builder p = new ParetoFront.Builder()
                .add(criteria1)
                .add(criteria2)
                .add(criteria3)
                .add(criteria4)
                .add(criteria5)
                .add(criteria6);
        System.out.println(p);
    }

}
