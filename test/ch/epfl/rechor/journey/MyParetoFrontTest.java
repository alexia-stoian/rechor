package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static ch.epfl.rechor.journey.PackedCriteria.withDepMins;
import static org.junit.jupiter.api.Assertions.*;

import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

public class MyParetoFrontTest {
    private ParetoFront emptyFront;
    private ParetoFront singleElementFront;
    private ParetoFront multipleElementFront;

    @BeforeEach
    void setup() {
        emptyFront = ParetoFront.EMPTY;

        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(PackedCriteria.pack(480, 2, 0));
        singleElementFront = builder.build();

        ParetoFront.Builder multipleBuilder = new ParetoFront.Builder();
        multipleBuilder.add(PackedCriteria.pack(480, 2, 0));
        multipleBuilder.add(PackedCriteria.pack(481, 1, 0));
        multipleBuilder.add(PackedCriteria.pack(482, 0, 0));
        multipleElementFront = multipleBuilder.build();
    }

    @Test
    void testEmptyParetoFront() {
        assertEquals(0, emptyFront.size());
        assertThrows(NoSuchElementException.class, () -> emptyFront.get(480, 2));
    }

    @Test
    void testSingleElementFront() {
        assertEquals(1, singleElementFront.size());
        assertDoesNotThrow(() -> singleElementFront.get(480, 2));
        assertThrows(NoSuchElementException.class, () -> singleElementFront.get(500, 2));
    }

    @Test
    void testMultipleElementFront() {
        assertEquals(3, multipleElementFront.size());
        assertDoesNotThrow(() -> multipleElementFront.get(480, 2));
        assertDoesNotThrow(() -> multipleElementFront.get(481, 1));
        assertDoesNotThrow(() -> multipleElementFront.get(482, 0));
        assertThrows(NoSuchElementException.class, () -> multipleElementFront.get(500, 2));
    }

    @Test
    void testForEach() {
        AtomicLong count = new AtomicLong(0);
        multipleElementFront.forEach(value -> count.incrementAndGet());
        assertEquals(3, count.get());
    }

    @Test
    void testBuilderIsEmpty() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        assertTrue(builder.isEmpty());
    }

    @Test
    void testBuilderAddAndClear() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(480, 2, 0);
        assertFalse(builder.isEmpty());
        builder.clear();
        assertTrue(builder.isEmpty());
    }

    @Test
    void testBuilderAddAll() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        builder1.add(480, 2, 0);

        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        builder2.add(481, 1, 0);

        builder1.addAll(builder2);
        assertFalse(builder1.isEmpty());
        ParetoFront builtFront = builder1.build();
        assertEquals(2, builtFront.size());
    }


    @Test
    void testFullyDominates() {
        ParetoFront.Builder builder0 = new ParetoFront.Builder();
        builder0.add(PackedCriteria.withDepMins(PackedCriteria.pack(481, 1, 0), 480));

        ParetoFront.Builder compare1 = new ParetoFront.Builder();
        compare1.add(PackedCriteria.pack(480, 2, 0));
        compare1.add(PackedCriteria.pack(482, 1, 0));

        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        builder1.add(PackedCriteria.withDepMins(PackedCriteria.pack(480, 2, 0), 480));
        builder1.add(PackedCriteria.withDepMins(PackedCriteria.pack(482, 1, 0), 480));

        ParetoFront.Builder compare2 = new ParetoFront.Builder();
        compare2.add(PackedCriteria.pack(485, 3, 0));
        compare2.add(PackedCriteria.pack(481, 1, 0));

        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        builder2.add(PackedCriteria.withDepMins(PackedCriteria.pack(485, 3, 0), 480));
        builder2.add(PackedCriteria.withDepMins(PackedCriteria.pack(481, 1, 0), 480));

        ParetoFront.Builder compare3 = new ParetoFront.Builder();
        compare3.add(PackedCriteria.withDepMins(PackedCriteria.pack(480, 1, 0), 480));

        ParetoFront.Builder builder3 = new ParetoFront.Builder();
        builder3.add(PackedCriteria.withDepMins(PackedCriteria.pack(480, 1, 0), 480));

        ParetoFront.Builder compare4 = new ParetoFront.Builder();
        compare4.add(PackedCriteria.pack(485, 3, 0));
        compare4.add(PackedCriteria.pack(480, 2, 0));

        ParetoFront.Builder builder4 = new ParetoFront.Builder();
        builder4.add(PackedCriteria.withDepMins(PackedCriteria.pack(485, 3, 0), 470));
        builder4.add(PackedCriteria.withDepMins(PackedCriteria.pack(480, 2, 0), 470));

        ParetoFront.Builder compare5 = new ParetoFront.Builder();
        compare5.add(PackedCriteria.pack(485, 3, 0));
        compare5.add(PackedCriteria.pack(480, 2, 0));

        ParetoFront.Builder compare6 = new ParetoFront.Builder();
        ParetoFront.Builder compare7 = new ParetoFront.Builder();

        ParetoFront.Builder builder5 = new ParetoFront.Builder();
        builder5.add(PackedCriteria.withDepMins(PackedCriteria.pack(485, 3, 0), 480));
        builder5.add(PackedCriteria.withDepMins(PackedCriteria.pack(480, 2, 0), 480));

        // Corrected assertions
        assertFalse(builder0.fullyDominates(compare1, 0)); // Expected false
        assertFalse(builder1.fullyDominates(compare2, 0)); // Expected false
        assertFalse(builder2.fullyDominates(compare3, 0)); // Expected false
        assertTrue(builder1.fullyDominates(compare4, 0));  // Expected true
        assertTrue(builder4.fullyDominates(compare5, 0));  // Expected true

        // Empty case handling (assuming empty compareX should return true)
        assertTrue(builder4.fullyDominates(compare6, 475)); // Empty compare6
        assertTrue(compare6.fullyDominates(compare7, 475)); // Both empty
    }

    @Test
    void getTest21() {
        ParetoFront.Builder builder = new ParetoFront.Builder();

        // Use PackedCriteria to correctly encode the tuple
        long packedValue = PackedCriteria.pack(0, 0, 0);
        builder.add(packedValue);

        ParetoFront front = builder.build();

        // Get the packed value using correct arrMins and changes
        assertEquals(packedValue, front.get(0, 0));
    }


    @Test
    void getTest2() {
        ParetoFront.Builder builder = new ParetoFront.Builder();

        // Properly encode the values using PackedCriteria
        long packedTuple = PackedCriteria.pack(1 - 240, 1, 0);
        builder.add(packedTuple);

        ParetoFront front = builder.build();

        // Check if we can retrieve the correct packed tuple
        assertEquals(packedTuple, front.get(1 - 240, 1));
    }


    @Test
    void forEachTest() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(0b00000000_00000000_0000000_10000001_00000000_00000000_00000000_00000000L);
        builder.add(0b00000000_00000000_0000000_00000010_00000000_00000000_00000000_00000000L);
        ParetoFront front = builder.build();

       // front.forEach(value -> System.out.println(value));
    }

    @Test
    void empty() {
        ParetoFront front = ParetoFront.EMPTY;

        assertEquals(0, front.size());
    }
    @Test
    void sizeTest() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(0x00_00_00_02_00_00_00_00L);
        builder.add(0x00_00_02_01_00_00_00_00L);
        ParetoFront paretoFront = builder.build();
        assertEquals(2, paretoFront.size());
    }

    @Test
    void sizeTestMany() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(0x00_00_01_1F_00_00_00_00L);
        builder.add(0x00_00_02_1E_00_00_00_00L);
        builder.add(0x00_00_03_1D_00_00_00_00L);
        builder.add(0x00_00_04_1C_00_00_00_00L);
        builder.add(0x00_00_05_1B_00_00_00_00L);
        builder.add(0x00_00_06_1A_00_00_00_00L);
        builder.add(0x00_00_07_19_00_00_00_00L);
        builder.add(0x00_00_08_18_00_00_00_00L);
        builder.add(0x00_00_09_17_00_00_00_00L);
        builder.add(0x00_00_0A_16_00_00_00_00L);
        builder.add(0x00_00_0B_15_00_00_00_00L);
        builder.add(0x00_00_0C_14_00_00_00_00L);
        builder.add(0x00_00_0D_13_00_00_00_00L);
        builder.add(0x00_00_0E_12_00_00_00_00L);
        builder.add(0x00_00_0F_11_00_00_00_00L);
        builder.add(0x00_00_11_0F_00_00_00_00L);
        builder.add(0x00_00_12_0E_00_00_00_00L);
        builder.add(0x00_00_13_0D_00_00_00_00L);
        builder.add(0x00_00_14_0C_00_00_00_00L);
        builder.add(0x00_00_15_0B_00_00_00_00L);
        builder.add(0x00_00_16_0A_00_00_00_00L);
        builder.add(0x00_00_17_09_00_00_00_00L);
        builder.add(0x00_00_18_08_00_00_00_00L);
        builder.add(0x00_00_19_07_00_00_00_00L);
        builder.add(0x00_00_1A_06_00_00_00_00L);
        builder.add(0x00_00_1B_05_00_00_00_00L);
        builder.add(0x00_00_1C_04_00_00_00_00L);
        builder.add(0x00_00_1D_03_00_00_00_00L);
        builder.add(0x00_00_1E_02_00_00_00_00L);
        builder.add(0x00_00_1F_01_00_00_00_00L);
        ParetoFront paretoFront = builder.build();
        assertEquals(30, paretoFront.size());
    }

    @Test
    void sizeTestZero() {
        ParetoFront.Builder builder = new ParetoFront.Builder(); // Ensure correct constructor is called
        ParetoFront paretoFront = builder.build(); // Should create an empty ParetoFront
        assertEquals(0, paretoFront.size()); // Check if size() correctly returns 0
    }

    @Test
    void getTest1() {
        ParetoFront.Builder builder = new ParetoFront.Builder();

        // Pack the expected tuple correctly using PackedCriteria
        long packedValue = PackedCriteria.pack(-240, 0, 0);

        builder.add(packedValue);
        ParetoFront front = builder.build();

        // Ensure get() retrieves the same packed value
        assertEquals(packedValue, front.get(-240, 0));
    }

}
