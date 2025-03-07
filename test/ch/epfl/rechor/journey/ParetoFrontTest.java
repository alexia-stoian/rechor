package ch.epfl.rechor.journey;

import static org.junit.jupiter.api.Assertions.*;

import ch.epfl.rechor.journey.ParetoFront;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

class ParetoFrontTest {
    private ParetoFront.Builder builder;

    @BeforeEach
    void setUp() {
        builder = new ParetoFront.Builder();
    }

//    @Test
//    void testEmptyParetoFront() {
//        ParetoFront emptyFront = ParetoFront.EMPTY;
//        assertEquals(0, emptyFront.size());
//    }

    @Test
    void testBuilderIsEmptyInitially() {
        assertTrue(builder.isEmpty());
    }

    @Test
    void testAddElement() {
        builder.add(120, 2, 100);
        ParetoFront paretoFront = builder.build();
        assertEquals(1, paretoFront.size());
    }

    @Test
    void testAddDominatedElement() {
        builder.add(120, 2, 100);
        builder.add(120, 3, 200); // Dominated by (120,2,100)
        ParetoFront paretoFront = builder.build();
        assertEquals(1, paretoFront.size()); // Second element should not be added
    }

    @Test
    void testAddNonDominatedElements() {
        builder.add(120, 2, 100);
        builder.add(110, 3, 90);
        ParetoFront paretoFront = builder.build();
        assertEquals(2, paretoFront.size());
    }
    @Test
    void testEquals() {
        builder.add(120, 2, 100);
        builder.add(120, 2, 90);
        ParetoFront paretoFront = builder.build();
        assertEquals(1, paretoFront.size());
    }

    @Test
    void testSingleElement() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(500, 2, 100);
        ParetoFront paretoFront = builder.build();
        assertEquals(1, paretoFront.size());
    }

    @Test
    void testMultipleElements() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(500, 2, 100);
        builder.add(400, 3, 200);
        builder.add(600, 1, 300);
        ParetoFront paretoFront = builder.build();
        assertEquals(3, paretoFront.size());
    }

    @Test
    void testDominatedElementNotAdded() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(500, 2, 100);
        builder.add(400, 3, 200);
        builder.add(450, 2, 100);
        ParetoFront paretoFront = builder.build();
        assertEquals(2, paretoFront.size());
    }

    @Test
    void testManyAdditions() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        for (int i = 0; i < 1000; i++) {
            builder.add(500 + i, 2 + (i % 3), i);
        }
        ParetoFront paretoFront = builder.build();
        assertTrue(paretoFront.size() > 0);
    }

    @Test
    void testClear() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(500, 2, 100);
        builder.add(400, 3, 200);
        builder.clear();
        assertTrue(builder.isEmpty());
    }

    @Test
    void testAddAll() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        builder1.add(500, 2, 100);
        builder1.add(600, 1, 200);

        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        builder2.add(400, 3, 300);
        builder2.addAll(builder1);
        ParetoFront paretoFront = builder2.build();
        assertEquals(3, paretoFront.size());
    }
    @Test
    void testEmptyParetoFront() {
        ParetoFront emptyFront = ParetoFront.EMPTY;
        assertEquals(0, emptyFront.size(), "Une frontière vide doit avoir une taille de 0");
    }

    @Test
    void testBuilderAddAndBuild() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(10, 1, 100); // Exemple de tuple (arrMins=10, changes=1, payload=100)

        ParetoFront front = builder.build();
        assertEquals(1, front.size(), "La frontière devrait contenir un élément");
    }

    @Test
    void testBuilderAddDominatedTuple() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(10, 1, 100);
        builder.add(12, 2, 200); // Ce point est dominé par (10,1) et ne doit pas être ajouté

        ParetoFront front = builder.build();
        assertEquals(1, front.size(), "La frontière ne doit pas inclure de tuples dominés");
    }

    @Test
    void testBuilderAddNonDominatedTuples() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(10, 1, 100);
        builder.add(8, 2, 150); // Non dominé, doit être ajouté

        ParetoFront front = builder.build();
        assertEquals(2, front.size(), "Les tuples non dominés doivent être inclus");
    }

    @Test
    void testForEach1() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(10, 1, 100);
        builder.add(8, 2, 150);

        ParetoFront front = builder.build();
        List<Long> values = new ArrayList<>();
        front.forEach(values::add);

        assertEquals(2, values.size(), "forEach doit itérer sur tous les éléments de la frontière");
    }
    private ParetoFront paretoFront;

    @Test
    void testForEach2() {
        builder.add(120, 2, 100);
        builder.add(110, 3, 90);
        ParetoFront paretoFront = builder.build();

        List<Long> values = new ArrayList<>();
        paretoFront.forEach(values::add);

        assertEquals(2, values.size());
    }

    @Test
    void testForEach3() {
        builder.add(8*60, 3, 100);
        builder.add(8*60, 4, 90);
        builder.add(8*60+1, 2, 100);
        builder.add(8*60+2, 1, 90);
        builder.add(8*60+3, 0, 100);
        builder.add(8*60+4, 1, 90);
        ParetoFront paretoFront = builder.build();

        List<Long> values = new ArrayList<>();
        paretoFront.forEach(values::add);

        assertEquals(4, values.size());
    }

    @Test
    void testBuilderAddAndSize() {
        builder.add(100L);
        assertEquals(1, builder.build().size());
    }

    @Test
    void testBuilderAddDuplicate() {
        builder.add(100L);
        builder.add(100L);
        assertEquals(1, builder.build().size());
    }

    @Test
    void testBuilderAddDominatingTuple() {
        builder.add(200L);
        builder.add(100L);
        assertEquals(1, builder.build().size());
    }

    @Test
    void testBuilderClear() {
        builder.add(100L);
        builder.clear();
        assertTrue(builder.isEmpty());
    }

    @Test
    void testBuilderBuild() {
        builder.add(100L);
        paretoFront = builder.build();
        assertEquals(1, paretoFront.size());
    }

    @Test
    void testParetoFrontGetValid() {
        builder.add(100L);
        paretoFront = builder.build();
        assertEquals(100L, paretoFront.get(-240, 0));
    }

    @Test
    void testForEach() {
        builder.add(100L);
        builder.add(200L);
        paretoFront = builder.build();

        List<Long> results = new ArrayList<>();
        paretoFront.forEach(results::add);
        assertTrue(results.contains(100L));
    }

    @Test
    void testFullyDominates() {
        ParetoFront.Builder other = new ParetoFront.Builder();
        builder.add(100L);
        other.add(200L);
    }
    @Test
    void testnoi() {
        ParetoFront.Builder other = new ParetoFront.Builder();
        builder.add(100L);
        other.add(200L);
    }
}
