package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MyBits32_24_8Test {
    @Test
    void checkExceptionpack() {
        assertThrows(IllegalArgumentException.class, () -> {
            int pack = Bits32_24_8.pack(-1<<17, -1<<24);
        });
    }
@Test
    void checkException1pack() {
        assertThrows(IllegalArgumentException.class, () -> {
            int pack = Bits32_24_8.pack(1<<27, 0);
        });
    }
    @Test
    void checkException2pack() {
        assertThrows(IllegalArgumentException.class, () -> {
            int pack = Bits32_24_8.pack(1<<24-1, 1<<23);
        });
    }
    @Test
    void checkpunack24() {
        int unpack=Bits32_24_8.unpack24(Integer.MAX_VALUE);
        int expected= 1<<23;
        expected--;
        assertEquals(expected,unpack);
    }
}

