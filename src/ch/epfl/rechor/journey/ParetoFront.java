package ch.epfl.rechor.journey;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

public class ParetoFront {
    private static final int noCriteria = 2;
    public static ParetoFront EMPTY=new ParetoFront(new long[]{});
    final long[] tuples;

    private ParetoFront(long[] prive) {
        this.tuples = prive;
    }

    public int size() {
        if(!this.equals(EMPTY))
        return tuples.length;
        else return 0;
    }

    public long get(int arrMins, int changes) {
        for (int i = 0; i < this.size(); i ++) {
            int arrival = PackedCriteria.arrMins(tuples[i]);
            int ch = PackedCriteria.changes(tuples[i]);
            if (arrival == arrMins && ch == changes) {
                return tuples[i];
            }
        }
        throw new NoSuchElementException();
    }

    public void forEach(LongConsumer action) {
        for (long i : tuples) {
            action.accept(i);
        }
    }

    public static class Builder {
        private static final int capacity = 100;
        private long[] tuples;
        private int size;

        public Builder Builder() {
            this.tuples = new long[capacity];
            this.size = 0;
            return this;
        }

        public Builder Builder(Builder other) {
            this.tuples = other.tuples;
            this.size = other.size;
            return this;
        }

        public boolean isEmpty() {
            return this.size == 0;
        }

        public Builder clear() {
            this.size = 0;
            this.tuples = new long[capacity];
            return this;
        }

        public Builder add(long packedTuple) {
            boolean isDominated=false;
            boolean[]  mustErase=new boolean[this.size];
            int noErased=0;
            for(int i=0;i<this.size;i++)
            {
                if(PackedCriteria.dominatesOrIsEqual(tuples[i],packedTuple))
                {
                    isDominated=true;
                }
                else if(PackedCriteria.dominatesOrIsEqual(packedTuple,tuples[i]))
                {
                    mustErase[i]=true;
                    noErased++;
                }
            }
            if(isDominated){
                return this;
            }
            long[] newTuples=new long[this.size-noErased+1];
            int index=0;
            for(int i=0;i<this.size;i++)
            {
                if(!mustErase[i])
                {
                    newTuples[index++]=tuples[i];

                }
            }
            newTuples[index]=packedTuple;
            this.size=this.size-noErased+1;
            this.tuples=Arrays.copyOf(newTuples,this.size);
            Arrays.sort(tuples);
            return this;
        }

        public Builder add(int arrMins, int changes, int payload) {
            return add(PackedCriteria.pack(arrMins,changes,payload));

        }

        public Builder addAll(Builder other) {
            for (int i = 0; i < other.size; i++) {
                add(other.tuples[i]);
            }
            return this;
        }

        public boolean fullyDominates(Builder other, int depMins) {
            for (int i = 0; i < other.size; i++) {
                long packed = PackedCriteria.withDepMins(other.tuples[i], depMins);
                boolean isDominated = false;
                for (int j = 0; j < this.size; j++) {
                    if (PackedCriteria.dominatesOrIsEqual(this.tuples[j], packed)) {
                        isDominated = true;
                        break;
                    }
                }
                if (!isDominated) {
                    return false;
                }
            }
            return true;
        }
       public void forEach(LongConsumer action)
       {
           for(int i=0;i<size;i++)
           {
               action.accept(tuples[i]);
           }
       }
        public ParetoFront build()
        {
            return new ParetoFront(this.tuples);

        }

    }
}
