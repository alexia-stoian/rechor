package ch.epfl.rechor.journey;

import ch.epfl.rechor.PackedRange;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MyPackedRangeTest {
    @Test
    void testPackValidRange() {
        int start = 0xABCDE;
        int end = start + 0x12;
        int expected = (start << 8) | (end - start);
        assertEquals(expected, PackedRange.pack(start, end));
    }

    @Test
    void testPackThrowsExceptionForInvalidStart() {
        int start = 0x1000000; // Out of range for 24 bits
        int end = start + 10;
        assertThrows(IllegalArgumentException.class, () -> PackedRange.pack(start, end));
    }

    @Test
    void testPackThrowsExceptionForInvalidLength() {
        int start = 0xABCDE;
        int end = start + 0x100; // Out of range for 8 bits
        assertThrows(IllegalArgumentException.class, () -> PackedRange.pack(start, end));
    }

    @Test
    void testLength1() {
        int start = 0x123456;
        int end = start + 50;
        int packed = PackedRange.pack(start, end);
        assertEquals(50, PackedRange.length(packed));
    }

    @Test
    void testStartInclusive1() {
        int start = 0x654321;
        int end = start + 20;
        int packed = PackedRange.pack(start, end);
        assertEquals(start, PackedRange.startInclusive(packed));
    }

    @Test
    void testEndExclusive1() {
        int start = 0x111111;
        int end = start + 30;
        int packed = PackedRange.pack(start, end);
        assertEquals(end, PackedRange.endExclusive(packed));
    }

    @Test
    void testPackAndUnpackMinimumValues() {
        int start = 0x0;
        int end = start + 1;
        int packed = PackedRange.pack(start, end);
        assertEquals(1, PackedRange.length(packed));
        assertEquals(start, PackedRange.startInclusive(packed));
        assertEquals(end, PackedRange.endExclusive(packed));
    }

    @Test
    void testPackAndUnpackMaximumValues() {
        int start = 0xFFFFFF - 0xFF;
        int end = 0xFFFFFF;
        int packed = PackedRange.pack(start, end);
        assertEquals(0xFF, PackedRange.length(packed));
        assertEquals(start, PackedRange.startInclusive(packed));
        assertEquals(end, PackedRange.endExclusive(packed));
    }

    @Test
    void testPackValidRange1() {
        int packed = PackedRange.pack(5, 10);
        assertEquals(5, PackedRange.startInclusive(packed));
        assertEquals(10, PackedRange.endExclusive(packed));
        assertEquals(5, PackedRange.length(packed));
    }

    @Test
    void testPackInvalidRangeTooLargeStart() {
        assertThrows(IllegalArgumentException.class, () -> PackedRange.pack(1 << 24, (1 << 24) + 5));
    }

    @Test
    void testPackInvalidRangeTooLargeLength() {
        assertThrows(IllegalArgumentException.class, () -> PackedRange.pack(0, 300));
    }

    @Test
    void testPackSingleElementRange() {
        int packed = PackedRange.pack(7, 8);
        assertEquals(7, PackedRange.startInclusive(packed));
        assertEquals(8, PackedRange.endExclusive(packed));
        assertEquals(1, PackedRange.length(packed));
    }

    @Test
    void testStartInclusive() {
        int packed = PackedRange.pack(12345, 12350);
        assertEquals(12345, PackedRange.startInclusive(packed));
    }

    @Test
    void testEndExclusive() {
        int packed = PackedRange.pack(200, 210);
        assertEquals(210, PackedRange.endExclusive(packed));
    }

    @Test
    void testLength() {
        int packed = PackedRange.pack(50, 75);
        assertEquals(25, PackedRange.length(packed));
    }

    @Test
    void testPackNegativeStart() {
        assertThrows(IllegalArgumentException.class, () -> PackedRange.pack(-1, 10));
    }


    @Test
    void testPackMaxValidStart() {
        int packed = PackedRange.pack((1 << 24) - 1, (1 << 24));
        assertEquals((1 << 24) - 1, PackedRange.startInclusive(packed));
        assertEquals((1 << 24), PackedRange.endExclusive(packed));
        assertEquals(1, PackedRange.length(packed));
    }

    @Test
    void testPackMaxValidLength() {
        int packed = PackedRange.pack(100, 100 + 255);
        assertEquals(100, PackedRange.startInclusive(packed));
        assertEquals(100 + 255, PackedRange.endExclusive(packed));
        assertEquals(255, PackedRange.length(packed));
    }
}
