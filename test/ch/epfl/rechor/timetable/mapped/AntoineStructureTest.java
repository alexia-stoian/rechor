package ch.epfl.rechor.timetable.mapped;


import org.junit.jupiter.api.Test;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.*;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Antoine Heurtier (393038)
 */
public class AntoineStructureTest {

    @Test
    public void structureWorksOnPDFData(){
        int ALIAS_ID = 0;
        int STATION_NAME_ID = 1;

        Structure STRUCTURE = new Structure(
                field(ALIAS_ID, U16),
                field(STATION_NAME_ID, U16));

        assertEquals(0, STRUCTURE.offset(ALIAS_ID, 0));
    }

    @Test
    public void structureSizeWorksOnNonTrivialValues(){
        Structure s = new Structure(
                Structure.field(0, U8),
                Structure.field(1, U16),
                Structure.field(2, S32)
        );
        assertEquals(7, s.totalSize());
    }

    @Test
    public void structureOffsetWorksOnNonTrivialValues(){
        Structure s = new Structure(
                Structure.field(0, U8),
                Structure.field(1, U16),
                Structure.field(2, S32)
        );
        assertEquals(14, s.offset(0, 2));
        assertEquals(15, s.offset(1, 2));
        assertEquals(17, s.offset(2, 2));
    }

    @Test
    void testStructureInvalidFieldIndex() {
        Structure s = new Structure(
                Structure.field(0, U8),
                Structure.field(1, U16)
        );
        // There are 2 fields. Trying to access field index 2 should result in ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> s.offset(2, 0));
    }

}
