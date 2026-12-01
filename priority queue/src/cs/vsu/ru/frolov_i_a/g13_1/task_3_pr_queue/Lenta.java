package cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue;

public class Lenta {
    private final long time;
    private final long id;
    private final int firstIndexRec;

    public Lenta(long time, long id, int firstIndexRec){
        this.time = time;
        this.id = id;
        this.firstIndexRec = firstIndexRec;
    }

    public long getTime(){
        return time;
    }

    public long getId(){
        return id;
    }
    public long getFirstIndexRec(){
        return firstIndexRec;
    }
    @Override
    public String toString() {
        return "Lenta{time=" + time + ", id=" + id + ", firstIndex=" + firstIndexRec + "}";
    }

}
