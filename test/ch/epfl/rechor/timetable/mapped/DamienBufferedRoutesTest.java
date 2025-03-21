package ch.epfl.rechor.timetable.mapped;


import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The class MyBufferedRoutes
 *
 * @author Damien de Ryck (371959)
 * @author Alexandre Alalouf (378943)
 */

public class DamienBufferedRoutesTest {

    private HexFormat hexFormat = HexFormat.ofDelimiter(" ");
    private byte[] bytes = hexFormat.parseHex("00 07 00 04 00 02 00 03 7A");
    private ByteBuffer buffer = ByteBuffer.wrap(bytes);
    private List<String> strings = new ArrayList<>();
    private BufferedRoutes bufferedRoutes;

    @Test
    void nameWorksOnNonTrivialBuffer(){
        strings.add("1");
        strings.add("70");
        strings.add("Anet");
        strings.add("Ins");
        strings.add("Lausanne");
        strings.add("Losanna");
        strings.add("Palézieux");
        strings.add("IR15");
        bufferedRoutes = new BufferedRoutes(strings,buffer);
        assertEquals("IR15", bufferedRoutes.name(0));
    }

    @Test
    void nameWorksOnTrivialBuffer(){
        bufferedRoutes = new BufferedRoutes(strings,buffer);
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedRoutes.name(-5));
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedRoutes.name(bufferedRoutes.size()));
    }


    @Test
    void vehiculeWorksOnNonTrivialBuffer(){
        bufferedRoutes = new BufferedRoutes(strings,buffer);
        assertEquals(Vehicle.TRAM,bufferedRoutes.vehicle(0));
    }

    @Test
    void vehiculeWorksOnTrivialBuffer(){
        bufferedRoutes = new BufferedRoutes(strings,buffer);
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedRoutes.vehicle(-5));
        assertThrows(IndexOutOfBoundsException.class, ()-> bufferedRoutes.vehicle(bufferedRoutes.size()));
    }

    @Test
    void sizeWorksOnNonTrivialBuffer(){
        bufferedRoutes = new BufferedRoutes(strings,buffer);
        assertEquals(3,bufferedRoutes.size());
    }

    @Test
    void sizeWorksOnTrivialBuffer(){
        byte[] bytes = hexFormat.parseHex("");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        bufferedRoutes = new BufferedRoutes(strings,buffer);
        assertEquals(0,bufferedRoutes.size());
    }
}
