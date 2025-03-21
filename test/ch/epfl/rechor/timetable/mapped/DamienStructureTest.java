package ch.epfl.rechor.timetable.mapped;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The class MyStructureTest
 *
 * @author Damien de Ryck (371959)
 * @author Alexandre Alalouf (378943)
 */

public class DamienStructureTest {

    @Test
    void totalSizeWorksEmptyStructure(){
        Structure structure = new Structure();
        assertEquals(0,structure.totalSize());
    }

    @Test
    void totalSizeWorksOnNonTrivialStructure(){
        Structure structure = new Structure(
                new Structure.Field(0, Structure.FieldType.U16),
                new Structure.Field(1, Structure.FieldType.S32),
                new Structure.Field(2, Structure.FieldType.S32));
        assertEquals(10, structure.totalSize());
    }

    @Test
    void offsetWorksOnNonTrivialStructure() {
        Structure structure = new Structure(
                new Structure.Field(0, Structure.FieldType.U16),
                new Structure.Field(1, Structure.FieldType.S32),
                new Structure.Field(2, Structure.FieldType.S32));
        assertEquals(36 ,structure.offset(2, 3));
    }

    @Test
    void offsetWorksOnEmptyStructure() {
        Structure structure = new Structure();
        assertThrows(IndexOutOfBoundsException.class, () -> structure.offset(0, 0));
    }

    @Test
    void offsetWorksOnInvalidFieldIndex() {
        Structure structure = new Structure(
                new Structure.Field(0, Structure.FieldType.U16),
                new Structure.Field(1, Structure.FieldType.S32),
                new Structure.Field(2, Structure.FieldType.S32));
        assertThrows(IndexOutOfBoundsException.class, () -> structure.offset(3, 4));
    }
}
