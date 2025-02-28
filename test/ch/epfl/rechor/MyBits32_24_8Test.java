package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MyBits32_24_8Test {
    @Test
    void testPackValidValues() {
        int bits24 = 0xABCDE;
        int bits8 = 0x12;
        int packed = Bits32_24_8.pack(bits24, bits8);
        assertEquals(0xABCDE12, packed);
    }

    @Test
    void testPackInvalidBits24() {
        int bits24 = 0x1000000; // 25 bits, dépasse 24 bits
        int bits8 = 0x12;
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8));
    }

    @Test
    void testPackInvalidBits8() {
        int bits24 = 0xABCDE;
        int bits8 = 0x100; // 9 bits, dépasse 8 bits
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8));
    }

    @Test
    void testUnpack24() {
        int bits32 = 0xABCDE12;
        assertEquals(0xABCDE, Bits32_24_8.unpack24(bits32));
    }

    @Test
    void testUnpack8() {
        int bits32 = 0xABCDE12;
        assertEquals(0x12, Bits32_24_8.unpack8(bits32));
    }

    @Test
    void testPackZeroValues() {
        int packed = Bits32_24_8.pack(0x0, 0x0);
        assertEquals(0x0, packed);
    }

    @Test
    void testPackMaxValues() {
        int packed = Bits32_24_8.pack(0xFFFFFF, 0xFF);
        assertEquals(0xFFFFFFFF, packed);
    }

    @Test
    void testUnpack24FromMaxPacked() {
        int bits32 = 0xFFFFFFFF;
        assertEquals(0xFFFFFF, Bits32_24_8.unpack24(bits32));
    }

    @Test
    void testUnpack8FromMaxPacked() {
        int bits32 = 0xFFFFFFFF;
        assertEquals(0xFF, Bits32_24_8.unpack8(bits32));
    }

    @Test
    void testPackAndUnpackConsistency() {
        int bits24 = 0x123456;
        int bits8 = 0xAB;
        int packed = Bits32_24_8.pack(bits24, bits8);
        assertEquals(bits24, Bits32_24_8.unpack24(packed));
        assertEquals(bits8, Bits32_24_8.unpack8(packed));
    }

    @Test
    void testPackNegativeBits24() {
        int bits24 = -1;
        int bits8 = 0x12;
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8));
    }

    @Test
    void testPackNegativeBits8() {
        int bits24 = 0xABCDE;
        int bits8 = -1;
        assertThrows(IllegalArgumentException.class, () -> Bits32_24_8.pack(bits24, bits8));
    }

    @Test
    void testUnpack24FromZero() {
        int bits32 = 0x00000000;
        assertEquals(0x0, Bits32_24_8.unpack24(bits32));
    }

    @Test
    void testUnpack8FromZero() {
        int bits32 = 0x00000000;
        assertEquals(0x0, Bits32_24_8.unpack8(bits32));
    }

    @Test
    void testUnpack24FromRandomValue() {
        int bits32 = 0x7F123456;
        assertEquals(0x7F1234, Bits32_24_8.unpack24(bits32));
    }

    @Test
    void testUnpack8FromRandomValue() {
        int bits32 = 0x7F123456;
        assertEquals(0x56, Bits32_24_8.unpack8(bits32));
    }
}

