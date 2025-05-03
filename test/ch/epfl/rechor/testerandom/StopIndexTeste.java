package ch.epfl.rechor.testerandom;

import ch.epfl.rechor.StopIndex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class StopIndexTeste {
    private StopIndex index;

    @BeforeEach
    void setUp() {
        List<String> stops = List.of(
                "Mézières VD, village",
                "Mézières FR, village",
                "Mézery-près-Donneloye, village",
                "Charleville-Mézières",
                "Lausanne"
        );

        Map<String, String> altNames = Map.of(
                "Lausanne", "Losanna",
                "Mézières FR, village","MZFR"
        );

        index = new StopIndex(stops, altNames);
    }

    @Test
    void testBasicMatching() {

        List<String> results = index.stopsMatching("mez vil", 10);
        assertEquals(List.of(
                "Mézières VD, village",
                "Mézières FR, village",
                "Mézery-près-Donneloye, village",
                "Charleville-Mézières"
        ), results);
    }

    @Test
    void testCaseInsensitivity() {
        List<String> results = index.stopsMatching("MeZ VIL", 10);
        // "MeZ" has uppercase Z → case-sensitive → should not match anything
        assertTrue(results.isEmpty());
    }

    @Test
    void testAccentInsensitivity() {
        List<String> results = index.stopsMatching("mezieres", 10);
        assertTrue(results.contains("Mézières FR, village"));
        assertTrue(results.contains("Mézières VD, village"));
    }

    @Test
    void testAlternativeName() {
        List<String> results = index.stopsMatching("losanna", 10);
        assertEquals(List.of("Lausanne"), results);
    }

    @Test
    void testScoreOrdering() {
        List<String> results = index.stopsMatching("mez vil", 2);
        // Only return top 2 highest scoring matches
        assertEquals(2, results.size());
        assertEquals("Mézières FR, village", results.get(1));
        assertEquals("Mézières VD, village", results.get(0));
    }

    @Test
    void testNoMatch() {
        List<String> results = index.stopsMatching("xyzabc", 5);
        assertTrue(results.isEmpty());
    }

    @Test
    void testDuplicateAvoidance() {
        List<String> results = index.stopsMatching("mez fr", 5);
        assertEquals(List.of("Mézières FR, village"), results);
    }
}
