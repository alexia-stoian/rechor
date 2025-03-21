package ch.epfl.rechor.timetable.mapped;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.journey.PackedCriteria;
import ch.epfl.rechor.timetable.Transfers;

import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.NoSuchElementException;

public class BufferedTransfers implements Transfers {
    private StructuredBuffer buffer;
    private static int DEP_STATION_ID=0;
    private static int ARR_STATION_ID=1;
    private static int TRANSFER_MINUTES=2;
    private static int capacity=0;
    private int[] range;
    Structure.Field structure0=new Structure.Field(DEP_STATION_ID, Structure.FieldType.U16);
    Structure.Field structure1=new Structure.Field(ARR_STATION_ID, Structure.FieldType.U16);
    Structure.Field structure2=new Structure.Field(TRANSFER_MINUTES	, Structure.FieldType.U8);

    public BufferedTransfers(ByteBuffer buffer)
    {
        this.buffer=new StructuredBuffer(new Structure(structure0,structure1,structure2),buffer);
        capacity=0;
        for (int i=0;i<this.buffer.size();i++)
        {
            capacity=Math.max(capacity,this.buffer.getU16(ARR_STATION_ID,i));
        }
        int start=0;
     if(this.size()!=0)   range= new int[capacity+1];
        if(this.size()!=0){
            range[this.buffer.getU16(ARR_STATION_ID,0)]=PackedRange.pack(0,1);
        }
        for(int i=1;i<this.buffer.size();i++)
        {
            if( this.buffer.getU16(ARR_STATION_ID,  i)!=this.buffer.getU16(ARR_STATION_ID,i-1))
            {
                range[this.buffer.getU16(ARR_STATION_ID,i)]=PackedRange.pack(start,i);
                start=i;
            }
        }
        if( this.size()>1&&this.buffer.getU16(ARR_STATION_ID,  this.buffer.size()-1)==this.buffer.getU16(ARR_STATION_ID,this.buffer.size()-2))
        {
            range[this.buffer.getU16(ARR_STATION_ID,this.buffer.size()-1)]=PackedRange.pack(start,this.buffer.size());
        }
//     if(this.size()!=0) {
//         range[this.buffer.getU16(ARR_STATION_ID, this.buffer.size() - 1)] = PackedRange.pack(start, this.buffer.size());
//     }
//     if(this.size()==0)
//     {
//         range[this.buffer.getU16(ARR_STATION_ID,0)]=PackedRange.pack(0,1);
//     }
    }
    @Override
    public int depStationId(int id) {

        if(id<0||id>= buffer.size())
            throw new IndexOutOfBoundsException();

        return buffer.getU16(DEP_STATION_ID,id);
    }

    @Override
    public int minutes(int id) {
        return buffer.getU8(TRANSFER_MINUTES,id);
    }

    @Override
    public int arrivingAt(int stationId) {
        if(stationId<0||stationId>=this.size()) throw new IndexOutOfBoundsException();
        if(this.size()==0)throw new IndexOutOfBoundsException();
        return range[stationId];
    }
/// exceptions
    @Override
    public int minutesBetween(int depStationId, int arrStationId) {
        if(depStationId<0)
            throw new IndexOutOfBoundsException();

        if(arrStationId<0||arrStationId> capacity||this.size()==0)
            throw new IndexOutOfBoundsException();
        int start= PackedRange.startInclusive(range[arrStationId]);
        int end=PackedRange.endExclusive(range[arrStationId]);
        for(int i=start;i<end;i++)
        {
            if(this.buffer.getU16(DEP_STATION_ID,i)==depStationId(depStationId))
            {
                return this.buffer.getU8(TRANSFER_MINUTES,i);
            }
        }
        throw new NoSuchElementException();
    }

    @Override
    public int size() {
        return buffer.size();
    }
}
