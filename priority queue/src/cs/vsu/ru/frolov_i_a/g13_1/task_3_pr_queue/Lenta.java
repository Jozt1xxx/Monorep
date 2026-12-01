package cs.vsu.ru.frolov_i_a.g13_1.task_3_pr_queue;

public class Lenta {
    private final long time;
    private final long id;
    private final int firstIndex;

    public Lenta(long time, long id, int firstIndex){
        this.time = time;
        this.id = id;
        this.firstIndex = firstIndex;
    }

    public long getTime(){
        return time;
    }

    public long getId(){
        return id;
    }
    public long getFirstIndex(){
        return firstIndex;
    }

}
