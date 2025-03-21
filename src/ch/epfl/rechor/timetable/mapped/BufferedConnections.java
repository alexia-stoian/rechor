package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Connections;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static ch.epfl.rechor.Bits32_24_8.unpack24;
import static ch.epfl.rechor.Bits32_24_8.unpack8;

public class BufferedConnections implements Connections {
   private static int	DEP_STOP_ID=0;
    private static int DEP_MINUTES =1;
   private static int ARR_STOP_ID=2;
    private static int ARR_MINUTES =3;
    private static int	TRIP_POS_ID =4;

    private StructuredBuffer buffer;
    private IntBuffer succBuffer;
    Structure.Field structure0=new Structure.Field(DEP_STOP_ID, Structure.FieldType.U16);
    Structure.Field structure1=new Structure.Field(DEP_MINUTES, Structure.FieldType.U16);
    Structure.Field structure2=new Structure.Field(ARR_STOP_ID, Structure.FieldType.U16);
    Structure.Field structure3=new Structure.Field(ARR_MINUTES, Structure.FieldType.U16);
    Structure.Field structure4=new Structure.Field(TRIP_POS_ID, Structure.FieldType.U16);

    public BufferedConnections(ByteBuffer buffer, ByteBuffer succBuffer)
    {
    this.buffer=new StructuredBuffer(new Structure(structure0,structure1,structure2,structure3,structure4),buffer);
    this.succBuffer=succBuffer.asIntBuffer();
    //new StructuredBuffer(new Structure(new Structure.Field(0, Structure.FieldType.S32)),succBuffer);
    }

    @Override
    public int depStopId(int id) {
        return buffer.getU16(DEP_STOP_ID,id);
    }

    @Override
    public int depMins(int id) {
        return buffer.getU16(DEP_MINUTES,id);
    }

    @Override
    public int arrStopId(int id) {
        return buffer.getU16(ARR_STOP_ID,id);
    }

    @Override
    public int arrMins(int id) {
        return buffer.getU16(ARR_MINUTES,id);
    }

    @Override
    public int tripId(int id) {
        return unpack24(buffer.getS32(TRIP_POS_ID,id));
    }

    @Override
    public int tripPos(int id) {
        return unpack8(buffer.getS32(TRIP_POS_ID,id));
    }

    @Override
    public int nextConnectionId(int id) {
        return succBuffer.get(id);
    }

    @Override
    public int size() {
        return buffer.size();
    }
}
