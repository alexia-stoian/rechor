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
    void testLength() {
        int start = 0x123456;
        int end = start + 50;
        int packed = PackedRange.pack(start, end);
        assertEquals(50, PackedRange.length(packed));
    }

    @Test
    void testStartInclusive() {
        int start = 0x654321;
        int end = start + 20;
        int packed = PackedRange.pack(start, end);
        assertEquals(start, PackedRange.startInclusive(packed));
    }

    @Test
    void testEndExclusive() {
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
}
