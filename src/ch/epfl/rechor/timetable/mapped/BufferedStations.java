package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;


public final class BufferedStations implements Stations {
    private List<String> stringTable;
    private StructuredBuffer buffer;
    private static final int STATION_NAME_ID = 0;
    private static final int LONGITUDE = 1;
    private static final int LATITUDE = 2;


    public BufferedStations(List<String> stringTable, ByteBuffer buffer)
    {
        this.stringTable=stringTable;

        this.buffer = new StructuredBuffer(new Structure(new Structure.Field(STATION_NAME_ID, Structure.FieldType.U16),
                new Structure.Field(LONGITUDE, Structure.FieldType.S32),new Structure.Field(LATITUDE,Structure.FieldType.S32)), buffer);

    }

    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(STATION_NAME_ID,id));
    }

    @Override
    public double longitude(int id) {
       return  (buffer.getS32(LONGITUDE,id)) * Math.scalb(360d, -32);
    }

    @Override
    public double latitude(int id) {
        return  (buffer.getS32(LATITUDE,id)) * Math.scalb(360d, -32);
    }

    @Override
    public int size() {
        return buffer.size();
    }
}
