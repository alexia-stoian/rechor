package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

import java.nio.ByteBuffer;
import java.util.Arrays;

import static java.lang.reflect.Array.getShort;
import static javax.swing.UIManager.getInt;

public class StructuredBuffer {
    private Structure structure;
    ByteBuffer buffer;

    public StructuredBuffer(Structure structure,ByteBuffer buffer)
    {
        Preconditions.checkArgument(structure,buffer);
        this.structure=structure;
        this.buffer=buffer;
    }
    public int size()
    {
        return this.buffer.capacity();
    }
    public int getU8(int fieldIndex, int elementIndex)
    {
        return Byte.toUnsignedInt(buffer.get(structure.offset(fieldIndex,elementIndex))); }
    public int getU16(int fieldIndex, int elementIndex)
    {
        return Short.toUnsignedInt(buffer.getShort(structure.offset(fieldIndex,elementIndex)));
    }
    public int getS32(int fieldIndex, int elementIndex)
    {
        return buffer.getInt(structure.offset(fieldIndex,elementIndex));

    }

}
