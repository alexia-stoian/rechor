package ch.epfl.rechor.journey;

import static ch.epfl.rechor.journey.PackedCriteria.pack;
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
    @Test
    public void paretoFrontBuilderWorksOnNonArbitrary(){
        ParetoFront.Builder pfbt = new ParetoFront.Builder();
        pfbt
                .add(240, 2, 1)
                .add(0L)
                .add(100, 2, 1001010010);

        ParetoFront pf = pfbt.build();

    //    System.out.println(pfbt);
        assertEquals(1, pf.size());
    }

    @Test
    public void paretoFrontDoesNotKeepsTwoEqualCriteria(){
        ParetoFront.Builder pfbt = new ParetoFront.Builder();

        for (var t1 = 0; t1<2879; t1 += 1){
            for (var t2 = -240; t2 < 2879; t2+= 1){
                pfbt.add(t1, 0, 0);
                pfbt.add(t2, 0, 0);
            }
        }

       // System.out.println(pfbt);
    }

    @Test
    public void paretoFrontSortsInLexicoGraphicOrder(){
        ParetoFront.Builder pfbt = new ParetoFront.Builder();

        pfbt.add(100, 2, 923978);
        pfbt.add(19, 3, 0);
        pfbt.add(100, 3, 0);
        pfbt.add(18, 5, 0);

       // System.out.println(pfbt);
       // System.out.println(pfbt.build().size());
    }
    @Test
    public void FullyDominatesWorks(){
        ParetoFront.Builder pfbt = new ParetoFront.Builder();
        ParetoFront.Builder pfbt1 = new ParetoFront.Builder();

        pfbt.add(100, 2, 923978);
        pfbt.add(19, 3, 0);
        pfbt.add(100, 3, 0);
        pfbt.add(18, 5, 0);

        pfbt1.add(100, 3, 923978);
        pfbt1.add(19, 4, 0);
        pfbt1.add(100, 5, 0);
        pfbt1.add(18, 6, 0);

        pfbt.fullyDominates(pfbt1, 3855);
    }
    // Table growing
    // Check Order
    // A helper method to pack a tuple from arrival minutes, changes, and a payload.
    // (In the real project the packing must follow the documentation; here we simulate a packing.)

    @Test
    public void testEmptyParet3oFront() {
        // Check that the static EMPTY front has size 0.
        ParetoFront empty = ParetoFront.EMPTY;
        assertEquals(0, empty.size(), "EMPTY ParetoFront should have size 0");
    }

    @Test
    public void testAddAndBuild() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        // Add a tuple: (arrMins=480 [8h00], changes=3, payload=7)

        long tuple1 = pack(480, 3, 7);
        builder.add(tuple1);
        // The builder should no longer be empty.
        assertFalse(builder.isEmpty(), "Builder should not be empty after add");

        // Add a tuple that is not dominated: (arrMins=481, changes=2, payload=5)
        long tuple2 = pack(481, 2, 5);
        builder.add(tuple2);

        // Now, check that the built ParetoFront has size 2.
        ParetoFront front = builder.build();
        assertEquals(2, front.size(), "ParetoFront should contain 2 tuples");

        // Using forEach, collect the tuples in order.
        List<Long> collected = new ArrayList<>();
        front.forEach(value -> collected.add(value));
        // Ensure the order is lexicographical (i.e. the packed value of tuple1 is less than tuple2 if that is expected).
        assertTrue(collected.get(0) <= collected.get(1), "Tuples should be in lexicographic order");
    }

    @Test
    public void testAddDominatedTupleNotAdded() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        // Add a tuple.
        long tuple1 = pack(500, 2, 3);
        builder.add(tuple1);
        // Try adding a dominated tuple (same arrival but more changes).
        long tupleDominated = pack(500, 3, 9);
        builder.add(tupleDominated);
        // The builder should still contain only the non-dominated tuple.
        ParetoFront front = builder.build();
        assertEquals(1, front.size(), "Dominated tuple should not be added");
        // get() should return tuple1.
        long retrieved = front.get(500, 2);
        assertEquals(tuple1, retrieved, "Retrieved tuple should be the non-dominated one");
    }

    @Test
    public void testAddTupleThatDominatesPrevious() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        // Add an initial tuple.
        long tuple1 = pack(600, 4, 2);
        builder.add(tuple1);
        // Add a tuple that dominates tuple1 (same arrival, but fewer changes).
        long tupleDominating = pack(600, 3, 8);
        builder.add(tupleDominating);
        ParetoFront front = builder.build();
        assertEquals(1, front.size(), "The dominating tuple should replace the dominated one");
        long retrieved = front.get(600, 3);
        assertEquals(tupleDominating, retrieved, "Retrieved tuple should be the dominating one");
        // Trying to get tuple1 should throw exception.
        assertThrows(NoSuchElementException.class, () -> front.get(600, 4));
    }

    @Test
    public void testAddA4ll() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        builder1.add(pack(700, 2, 1));
        builder1.add(pack(710, 1, 2));

        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        builder2.add(pack(700, 3, 5));  // dominated by builder1's (700,2,...)
        builder2.add(pack(720, 0, 4));  // not dominated

        // Add all from builder2 to builder1.
        builder1.addAll(builder2);
        ParetoFront front = builder1.build();
        // Expected tuples: (700,2,), (710,1,), and (720,0,). The dominated (700,3,) is skipped.
        assertEquals(3, front.size(), "addAll should merge non-dominated tuples only");
    }
    @Test
    public void testForEachOrderAndImmutability() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        // Add several tuples in an order that forces insertion in the middle.
        builder.add(pack(900, 3, 1));
        builder.add(pack(880, 4, 2));
        builder.add(pack(910, 1, 3));
        builder.add(pack(880, 3, 4)); // should dominate (880,4,*)

        ParetoFront front = builder.build();
        List<Long> tuples = new ArrayList<>();
        front.forEach(tuples::add);
        // Check that the tuples are sorted in lexicographic order
        for (int i = 0; i < tuples.size() - 1; i++) {
            assertTrue(tuples.get(i) <= tuples.get(i + 1),
                    "Tuples must be in lexicographic order");
        }

        // Check immutability: modifying the builder after build should not affect the built ParetoFront.
        builder.clear();
        List<Long> tuplesAfterClear = new ArrayList<>();
        front.forEach(tuplesAfterClear::add);
        assertEquals(tuples, tuplesAfterClear, "Built ParetoFront should remain immutable");
    }

    @Test
    public void testCopyConstructorIndependence() {
        ParetoFront.Builder original = new ParetoFront.Builder();
        original.add(pack(1000, 2, 5));
        ParetoFront.Builder copy = new ParetoFront.Builder(original);
        // Modify the copy.
        copy.add(pack(1010, 1, 7));
        // The original should remain unchanged.
        ParetoFront frontOriginal = original.build();
        ParetoFront frontCopy = copy.build();
        assertEquals(1, frontOriginal.size(), "Original builder must remain unchanged after copy modifications");
        assertEquals(2, frontCopy.size(), "Copy should have both tuples");
    }

    @Test
    public void testGetNotFound() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(pack(1100, 3, 2));
        ParetoFront front = builder.build();
        // Requesting a tuple that is not present should throw NoSuchElementException.
        assertThrows(NoSuchElementException.class, () -> front.get(1100, 2),
                "Requesting a non-existent tuple should throw an exception");
    }

    @Test
    public void testCapacityExpansion() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        // Add more tuples than the initial capacity (for example, assume initial capacity is very low).
        for (int i = 0; i < 50; i++) {
            // Use slightly increasing arrival times and varying changes.
            builder.add(pack(1200 + i, i % 5, i));
        }
        ParetoFront front = builder.build();
        // We cannot predict exact size if some tuples dominate others,
        // but we can at least check that no exception was thrown and the front is not empty.
        assertTrue(front.size() > 0, "Front should have some tuples after many additions");
    }
}
