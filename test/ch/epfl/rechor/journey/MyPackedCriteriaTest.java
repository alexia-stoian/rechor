package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyPackedCriteriaTest
{
    @Test
    void testPackValidValues() {
        int arrMins = 500;
        int changes = 5;
        int payload = 12345;
        long packed = PackedCriteria.pack(arrMins, changes, payload);
        assertEquals(arrMins, PackedCriteria.arrMins(packed));
        assertEquals(changes, PackedCriteria.changes(packed));
        assertEquals(payload, PackedCriteria.payload(packed));
    }

    @Test
    void testPackThrowsExceptionForInvalidArrMins() {
        int arrMins = 3000; // Out of range
        int changes = 5;
        int payload = 12345;
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(arrMins, changes, payload));
    }

    @Test
    void testPackThrowsExceptionForInvalidChanges() {
        int arrMins = 500;
        int changes = 128; // Out of 7-bit range
        int payload = 12345;
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(arrMins, changes, payload));
    }

    @Test
    void testHasDepMins() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(500, 5, 12345), 400);
        long packedWithoutDep = PackedCriteria.withoutDepMins(packedWithDep);
        assertTrue(PackedCriteria.hasDepMins(packedWithDep));
        assertFalse(PackedCriteria.hasDepMins(packedWithoutDep));
    }

    @Test
    void testDepMins() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(600, 3, 7890), 350);
        assertEquals(350, PackedCriteria.depMins(packed));
    }

    @Test
    void testDepMinsThrowsExceptionWhenAbsent() {
        long packed = PackedCriteria.pack(600, 3, 7890);
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.depMins(packed));
    }

    @Test
    void testDominatesOrIsEqual() {
        long criteria1 = PackedCriteria.pack(500, 3, 1000);
        long criteria2 = PackedCriteria.pack(500, 4, 1000);
        assertTrue(PackedCriteria.dominatesOrIsEqual(criteria1, criteria1));
        assertFalse(PackedCriteria.dominatesOrIsEqual(criteria2, criteria1));
    }

    @Test
    void testWithoutDepMins() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(500, 2, 9000), 400);
        long withoutDep = PackedCriteria.withoutDepMins(packed);
        assertFalse(PackedCriteria.hasDepMins(withoutDep));
    }

    @Test
    void testWithAdditionalChange() {
        long packed = PackedCriteria.pack(500, 2, 9000);
        long modified = PackedCriteria.withAdditionalChange(packed);
        assertEquals(3, PackedCriteria.changes(modified));
    }

    @Test
    void testWithPayload() {
        long packed = PackedCriteria.pack(500, 3, 1000);
        long modified = PackedCriteria.withPayload(packed, 2000);
        assertEquals(2000, PackedCriteria.payload(modified));
    }
}
