package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyPackedCriteriaTest
{
    @Test
    void testPack_ValidValues() {
        long packed = PackedCriteria.pack(300, 5, 42);
        assertEquals(300, PackedCriteria.arrMins(packed));
        assertEquals(5, PackedCriteria.changes(packed));
        assertEquals(42, PackedCriteria.payload(packed));
    }

    @Test
    void testPack_InvalidArrMins() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(-241, 5, 42));
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(2880, 5, 42));
    }

    @Test
    void testPack_InvalidChanges() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(300, 128, 42));
    }

    @Test
    void testHasDepMins() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(400, 3, 10), 120);
        assertTrue(PackedCriteria.hasDepMins(packed));
    }

    @Test
    void testDepMins() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(400, 3, 10), 120);
        assertEquals(120, PackedCriteria.depMins(packed));
    }

    @Test
    void testDepMins_ThrowsIfNoDepMins() {
        long packed = PackedCriteria.pack(400, 3, 10);
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.depMins(packed));
    }

    @Test
    void testArrMins() {
        long packed = PackedCriteria.pack(500, 2, 15);
        assertEquals(500, PackedCriteria.arrMins(packed));
    }

    @Test
    void testChanges() {
        long packed = PackedCriteria.pack(600, 4, 20);
        assertEquals(4, PackedCriteria.changes(packed));
    }

    @Test
    void testPayload() {
        long packed = PackedCriteria.pack(700, 1, 25);
        assertEquals(25, PackedCriteria.payload(packed));
    }

    @Test
    void testDominatesOrIsEqual() {
        long criteria1 = PackedCriteria.pack(500, 2, 10);
        long criteria2 = PackedCriteria.pack(500, 2, 10);
        assertTrue(PackedCriteria.dominatesOrIsEqual(criteria1, criteria2));
    }

    @Test
    void testDominatesOrIsEqual_InvalidComparison() {
        long criteria1 = PackedCriteria.withDepMins(PackedCriteria.pack(500, 2, 10), 100);
        long criteria2 = PackedCriteria.pack(500, 2, 10);
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.dominatesOrIsEqual(criteria1, criteria2));
    }

    @Test
    void testWithoutDepMins() {
        long criteria = PackedCriteria.withDepMins(PackedCriteria.pack(500, 3, 12), 250);
        long modified = PackedCriteria.withoutDepMins(criteria);
        assertFalse(PackedCriteria.hasDepMins(modified));
    }

    @Test
    void testWithDepMins() {
        long criteria = PackedCriteria.pack(600, 2, 5);
        long modified = PackedCriteria.withDepMins(criteria, 180);
        assertEquals(180, PackedCriteria.depMins(modified));
    }

    @Test
    void testWithAdditionalChange() {
        long criteria = PackedCriteria.pack(700, 1, 10);
        long modified = PackedCriteria.withAdditionalChange(criteria);
        assertEquals(2, PackedCriteria.changes(modified));
    }

    @Test
    void testWithPayload() {
        long criteria = PackedCriteria.pack(800, 3, 5);
        long modified = PackedCriteria.withPayload(criteria, 20);
        assertEquals(20, PackedCriteria.payload(modified));
    }

    @Test
    void testWithExtremeValues() {
        long packed = PackedCriteria.pack(2879, 0, Integer.MAX_VALUE);
        assertEquals(2879, PackedCriteria.arrMins(packed));
        assertEquals(0, PackedCriteria.changes(packed));
        assertEquals(Integer.MAX_VALUE, PackedCriteria.payload(packed));
    }

    @Test
    void testWithZeroValues() {
        long packed = PackedCriteria.pack(0, 0, 0);
        assertEquals(0, PackedCriteria.arrMins(packed));
        assertEquals(0, PackedCriteria.changes(packed));
        assertEquals(0, PackedCriteria.payload(packed));
    }

    @Test
    void testWithNegativePayload() {
        long packed = PackedCriteria.pack(500, 2, -1);
        assertEquals(-1, PackedCriteria.payload(packed));
    }

    @Test
    void testWithMaxChanges() {
        long packed = PackedCriteria.pack(500, 127, 10);
        assertEquals(127, PackedCriteria.changes(packed));
    }

    @Test
    void testWithoutDepMinsOnAlreadyWithoutDepMins() {
        long packed = PackedCriteria.pack(550, 2, 15);
        long modified = PackedCriteria.withoutDepMins(packed);
        assertEquals(packed, modified);
    }

    @Test
    void testWithDepMinsOnAlreadyWithDepMins() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(560, 3, 18), 100);
        long modified = PackedCriteria.withDepMins(packed, 200);
        assertEquals(200, PackedCriteria.depMins(modified));
    }

    @Test
    void testWithAdditionalChangeMultipleTimes() {
        long packed = PackedCriteria.pack(600, 1, 10);
        packed = PackedCriteria.withAdditionalChange(packed);
        packed = PackedCriteria.withAdditionalChange(packed);
        assertEquals(3, PackedCriteria.changes(packed));
    }

    @Test
    void testWithPayloadMultipleTimes() {
        long packed = PackedCriteria.pack(700, 3, 5);
        packed = PackedCriteria.withPayload(packed, 20);
        packed = PackedCriteria.withPayload(packed, 30);
        assertEquals(30, PackedCriteria.payload(packed));
    }
}
